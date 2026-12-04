package com.skillbridge.user.controller;

import com.skillbridge.user.model.*;
import com.skillbridge.user.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.skillbridge.user.dto.*;
import com.skillbridge.user.util.PasswordUtil;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserRepository users;
    public UserController(UserRepository users) { this.users = users; }

    static UserResponse map(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.getFieldOfExpertise(), u.getActive());
    }

    @GetMapping("/users")
    public List<UserResponse> getAll(@RequestParam(required = false) Role role) {
        return (role == null ? users.findAll() : users.findByRole(role)).stream().map(UserController::map).toList();
    }

    @GetMapping("/users/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return map(users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User " + id + " not found")));
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody User u) {
        if (users.findByEmail(u.getEmail()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        u.setId(null);
        u.setPassword(PasswordUtil.hash(u.getPassword()));
        if (u.getActive() == null) u.setActive(true);
        return map(users.save(u));
    }

    @PutMapping("/users/{id}")
    public UserResponse update(@PathVariable Long id, @RequestBody User in) {
        User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (in.getFullName() != null) u.setFullName(in.getFullName());
        if (in.getFieldOfExpertise() != null) u.setFieldOfExpertise(in.getFieldOfExpertise());
        if (in.getActive() != null) u.setActive(in.getActive());
        return map(users.save(u));
    }

    @PostMapping("/auth/login")
    public UserResponse login(@RequestBody LoginRequest req) {
        User u = users.findByEmail(req.email())
            .filter(x -> x.getPassword().equals(PasswordUtil.hash(req.password())) && Boolean.TRUE.equals(x.getActive()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return map(u);
    }
}
