package com.skillbridge.meeting.controller;

import com.skillbridge.meeting.model.*;
import com.skillbridge.meeting.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.skillbridge.meeting.client.*;
import com.skillbridge.meeting.dto.Decision;
import com.skillbridge.meeting.service.ConflictChecker;

@RestController
@RequestMapping("/api/meetings")
public class MeetingController {

    @GetMapping
    public List<Meeting> getAll() { return meetings.findAll(); }

    @GetMapping("/{id}")
    public Meeting getById(@PathVariable Long id) {
        return meetings.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meeting " + id + " not found"));
    }

    private static final List<MeetingStatus> ACTIVE = List.of(MeetingStatus.PENDING, MeetingStatus.ACCEPTED);
    private final MeetingRepository meetings;
    private final UserClient users;
    private final NotificationClient notifier;
    public MeetingController(MeetingRepository meetings, UserClient users, NotificationClient notifier) {
        this.meetings = meetings; this.users = users; this.notifier = notifier;
    }

    @GetMapping("/advisor/{advisorId}")
    public List<Meeting> byAdvisor(@PathVariable Long advisorId) { return meetings.findByAdvisorId(advisorId); }

    @GetMapping("/trainee/{traineeId}")
    public List<Meeting> byTrainee(@PathVariable Long traineeId) { return meetings.findByTraineeId(traineeId); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Meeting request(@Valid @RequestBody Meeting m) {
        users.requireRole(m.getTraineeId(), "TRAINEE");          // REST call to user-service
        Map<?, ?> advisor = users.requireRole(m.getAdvisorId(), "ADVISOR");
        m.setId(-1L);
        if (ConflictChecker.hasConflict(m, meetings.findByAdvisorIdAndStatusIn(m.getAdvisorId(), ACTIVE))
            || ConflictChecker.hasConflict(m, meetings.findByTraineeIdAndStatusIn(m.getTraineeId(), ACTIVE)))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Scheduling conflict with another meeting");
        m.setId(null);
        m.setStatus(MeetingStatus.PENDING);
        Meeting saved = meetings.save(m);
        notifier.notify(m.getAdvisorId(), null, "New meeting request", "Meeting request #" + saved.getId() + ": " + m.getTopic());
        return saved;
    }

    @PutMapping("/{id}/decision")
    public Meeting decide(@PathVariable Long id, @RequestBody Decision d) {
        Meeting m = getById(id);
        if (m.getStatus() != MeetingStatus.PENDING) throw new ResponseStatusException(HttpStatus.CONFLICT, "Meeting already decided");
        m.setStatus(MeetingStatus.valueOf(d.status()));
        m.setAdvisorNote(d.note());
        Map<?, ?> trainee = users.getUser(m.getTraineeId());
        if (m.getStatus() == MeetingStatus.ACCEPTED)
            notifier.notify(m.getTraineeId(), (String) trainee.get("email"), "Meeting confirmed",
                "Your meeting '" + m.getTopic() + "' on " + m.getStartTime() + " is confirmed.");
        else
            notifier.notify(m.getTraineeId(), null, "Meeting rejected", "Your meeting request '" + m.getTopic() + "' was rejected.");
        return meetings.save(m);
    }
}
