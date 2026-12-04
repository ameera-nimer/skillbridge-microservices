package com.skillbridge.assignment.controller;

import com.skillbridge.assignment.model.*;
import com.skillbridge.assignment.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.skillbridge.assignment.client.*;
import com.skillbridge.assignment.dto.GradeRequest;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    @GetMapping
    public List<Submission> getAll() { return submissions.findAll(); }

    @GetMapping("/{id}")
    public Submission getById(@PathVariable Long id) {
        return submissions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission " + id + " not found"));
    }

    private final SubmissionRepository submissions;
    private final AssignmentRepository assignments;
    private final UserClient users;
    private final NotificationClient notifier;
    public SubmissionController(SubmissionRepository submissions, AssignmentRepository assignments, UserClient users, NotificationClient notifier) {
        this.submissions = submissions; this.assignments = assignments; this.users = users; this.notifier = notifier;
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<Submission> byAssignment(@PathVariable Long assignmentId) { return submissions.findByAssignmentId(assignmentId); }

    @GetMapping("/trainee/{traineeId}")
    public List<Submission> byTrainee(@PathVariable Long traineeId) { return submissions.findByTraineeId(traineeId); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Submission submit(@Valid @RequestBody Submission s) {
        Assignment a = assignments.findById(s.getAssignmentId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assignment not found"));
        if (!Boolean.TRUE.equals(a.getPublished())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assignment is not published");
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(a.getOpenAt()) || now.isAfter(a.getDueAt()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Outside the allowed submission period");
        users.requireRole(s.getTraineeId(), "TRAINEE");
        Submission target = submissions.findByAssignmentIdAndTraineeId(a.getId(), s.getTraineeId()).orElse(s);
        if (target.getStatus() == SubmissionStatus.GRADED) throw new ResponseStatusException(HttpStatus.CONFLICT, "Already graded");
        target.setSolutionUrl(s.getSolutionUrl());
        target.setNotes(s.getNotes());
        target.setSubmittedAt(now);
        target.setStatus(SubmissionStatus.SUBMITTED);
        return submissions.save(target);
    }

    @PutMapping("/{id}/grade")
    public Submission grade(@PathVariable Long id, @RequestBody GradeRequest g) {
        Submission s = getById(id);
        if (g.grade() == null || g.grade() < 0 || g.grade() > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Grade must be 0-100");
        s.setGrade(g.grade());
        s.setFeedback(g.feedback());
        s.setStatus(SubmissionStatus.GRADED);
        Map<?, ?> t = users.getUser(s.getTraineeId());
        notifier.notify(s.getTraineeId(), (String) t.get("email"), "Assignment graded", "Grade: " + g.grade() + ". Feedback: " + g.feedback());
        return submissions.save(s);
    }
}
