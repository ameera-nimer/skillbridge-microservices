package com.skillbridge.application.controller;

import com.skillbridge.application.model.*;
import com.skillbridge.application.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.skillbridge.application.client.*;
import com.skillbridge.application.dto.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @GetMapping
    public List<Application> getAll() { return apps.findAll(); }

    @GetMapping("/{id}")
    public Application getById(@PathVariable Long id) {
        return apps.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application " + id + " not found"));
    }

    private final ApplicationRepository apps;
    private final UserClient users;
    private final ProgramClient programs;
    private final NotificationClient notifier;
    public ApplicationController(ApplicationRepository apps, UserClient users, ProgramClient programs, NotificationClient notifier) {
        this.apps = apps; this.users = users; this.programs = programs; this.notifier = notifier;
    }

    @GetMapping("/applicant/{applicantId}")
    public List<Application> byApplicant(@PathVariable Long applicantId) { return apps.findByApplicantId(applicantId); }

    @GetMapping("/status/{status}")
    public List<Application> byStatus(@PathVariable ApplicationStatus status) { return apps.findByStatus(status); }

    /** Aggregates data from user-service and program-service (inter-service REST read). */
    @GetMapping("/{id}/details")
    public ApplicationDetails details(@PathVariable Long id) {
        Application a = getById(id);
        return new ApplicationDetails(a, users.getUser(a.getApplicantId()), programs.getProgram(a.getProgramId()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Application create(@Valid @RequestBody Application a) {
        users.requireRole(a.getApplicantId(), a.getApplicantType().name());
        programs.getProgram(a.getProgramId());
        if (apps.existsByApplicantIdAndProgramIdAndStatusNot(a.getApplicantId(), a.getProgramId(), ApplicationStatus.REJECTED))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already applied to this program");
        a.setId(null);
        a.setStatus(ApplicationStatus.PENDING);
        a.setSubmittedAt(LocalDateTime.now());
        Application saved = apps.save(a);
        // notify administrators about the new application
        notifier.notify(0L, null, "New " + a.getApplicantType() + " application", "Application #" + saved.getId() + " is waiting for review");
        return saved;
    }

    @PutMapping("/{id}/decision")
    public Application decide(@PathVariable Long id, @RequestBody Decision d) {
        Application a = getById(id);
        if (a.getStatus() != ApplicationStatus.PENDING) throw new ResponseStatusException(HttpStatus.CONFLICT, "Application already decided");
        ApplicationStatus st = ApplicationStatus.valueOf(d.status());
        a.setStatus(st);
        a.setDecisionNote(d.note());
        Map<?, ?> u = users.getUser(a.getApplicantId());
        String email = (String) u.get("email");
        if (a.getApplicantType() == ApplicantType.ADVISOR && st == ApplicationStatus.ACCEPTED) {
            programs.assignAdvisor(a.getProgramId(), a.getApplicantId());
            notifier.notify(a.getApplicantId(), email, "Your SkillBridge IT login credentials",
                "Your advisor application was accepted. Log in with your e-mail " + email + " and the password you registered.");
        } else {
            notifier.notify(a.getApplicantId(), email, "Application " + st, "Your application #" + id + " was " + st);
        }
        return apps.save(a);
    }
}
