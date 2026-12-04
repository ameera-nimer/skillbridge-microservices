package com.skillbridge.program.controller;

import com.skillbridge.program.model.*;
import com.skillbridge.program.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.skillbridge.program.client.UserClient;

@RestController
@RequestMapping("/api/programs")
public class TrainingProgramController {

    @GetMapping
    public List<TrainingProgram> getAll() { return programs.findAll(); }

    @GetMapping("/{id}")
    public TrainingProgram getById(@PathVariable Long id) {
        return programs.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "TrainingProgram " + id + " not found"));
    }

    private final TrainingProgramRepository programs;
    private final TrainingFieldRepository fields;
    private final UserClient userClient;
    public TrainingProgramController(TrainingProgramRepository programs, TrainingFieldRepository fields, UserClient userClient) {
        this.programs = programs; this.fields = fields; this.userClient = userClient;
    }

    @GetMapping("/advisor/{advisorId}")
    public List<TrainingProgram> byAdvisor(@PathVariable Long advisorId) { return programs.findByAdvisorId(advisorId); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrainingProgram create(@Valid @RequestBody TrainingProgram pr) {
        if (!fields.existsById(pr.getFieldId())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown field");
        if (pr.getAdvisorId() != null) userClient.requireAdvisor(pr.getAdvisorId());
        pr.setId(null);
        return programs.save(pr);
    }

    @PutMapping("/{id}")
    public TrainingProgram update(@PathVariable Long id, @Valid @RequestBody TrainingProgram pr) {
        getById(id); pr.setId(id);
        if (pr.getAdvisorId() != null) userClient.requireAdvisor(pr.getAdvisorId());
        return programs.save(pr);
    }

    /** Link (assign) an advisor to a program. */
    @PutMapping("/{id}/advisor/{advisorId}")
    public TrainingProgram assignAdvisor(@PathVariable Long id, @PathVariable Long advisorId) {
        TrainingProgram pr = getById(id);
        userClient.requireAdvisor(advisorId);
        pr.setAdvisorId(advisorId);
        return programs.save(pr);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { programs.deleteById(id); }
}
