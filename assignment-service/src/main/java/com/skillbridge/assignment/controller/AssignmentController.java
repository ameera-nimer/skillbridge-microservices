package com.skillbridge.assignment.controller;

import com.skillbridge.assignment.model.*;
import com.skillbridge.assignment.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.skillbridge.assignment.client.ProgramClient;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    @GetMapping
    public List<Assignment> getAll() { return assignments.findAll(); }

    @GetMapping("/{id}")
    public Assignment getById(@PathVariable Long id) {
        return assignments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment " + id + " not found"));
    }

    private final AssignmentRepository assignments;
    private final ProgramClient programs;
    public AssignmentController(AssignmentRepository assignments, ProgramClient programs) { this.assignments = assignments; this.programs = programs; }

    @GetMapping("/program/{programId}")
    public List<Assignment> byProgram(@PathVariable Long programId, @RequestParam(defaultValue = "false") boolean publishedOnly) {
        return publishedOnly ? assignments.findByProgramIdAndPublishedTrue(programId) : assignments.findByProgramId(programId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Assignment create(@Valid @RequestBody Assignment a) {
        Map<?, ?> program = programs.getProgram(a.getProgramId());   // REST call to program-service
        Object owner = program.get("advisorId");
        if (owner == null || ((Number) owner).longValue() != a.getAdvisorId())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Advisor is not assigned to this program");
        if (!a.getDueAt().isAfter(a.getOpenAt())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dueAt must be after openAt");
        a.setId(null);
        a.setPublished(false);
        return assignments.save(a);
    }

    @PutMapping("/{id}/publish")
    public Assignment publish(@PathVariable Long id) { Assignment a = getById(id); a.setPublished(true); return assignments.save(a); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { assignments.deleteById(id); }
}
