package com.skillbridge.program.controller;

import com.skillbridge.program.model.*;
import com.skillbridge.program.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/fields")
public class TrainingFieldController {

    @GetMapping
    public List<TrainingField> getAll() { return fields.findAll(); }

    @GetMapping("/{id}")
    public TrainingField getById(@PathVariable Long id) {
        return fields.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "TrainingField " + id + " not found"));
    }

    private final TrainingFieldRepository fields;
    public TrainingFieldController(TrainingFieldRepository fields) { this.fields = fields; }

    @GetMapping("/search")
    public List<TrainingField> search(@RequestParam String q) { return fields.findByNameContainingIgnoreCase(q); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrainingField create(@Valid @RequestBody TrainingField f) { f.setId(null); return fields.save(f); }

    @PutMapping("/{id}")
    public TrainingField update(@PathVariable Long id, @Valid @RequestBody TrainingField f) {
        getById(id); f.setId(id); return fields.save(f);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { fields.deleteById(id); }
}
