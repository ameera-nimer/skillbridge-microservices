package com.skillbridge.notification.controller;

import com.skillbridge.notification.model.*;
import com.skillbridge.notification.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.skillbridge.notification.EmailSender;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @GetMapping
    public List<Notification> getAll() { return notifications.findAll(); }

    @GetMapping("/{id}")
    public Notification getById(@PathVariable Long id) {
        return notifications.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification " + id + " not found"));
    }

    private final NotificationRepository notifications;
    private final EmailSender email;
    public NotificationController(NotificationRepository notifications, EmailSender email) { this.notifications = notifications; this.email = email; }

    @GetMapping("/user/{userId}")
    public List<Notification> forUser(@PathVariable Long userId) { return notifications.findByUserIdOrderByCreatedAtDesc(userId); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notification create(@Valid @RequestBody Notification n) {
        n.setId(null);
        n.setCreatedAt(java.time.LocalDateTime.now());
        n.setReadFlag(false);
        n.setEmailSent(n.getEmail() != null && email.send(n.getEmail(), n.getSubject(), n.getMessage()));
        return notifications.save(n);
    }

    @PutMapping("/{id}/read")
    public Notification markRead(@PathVariable Long id) { Notification n = getById(id); n.setReadFlag(true); return notifications.save(n); }
}
