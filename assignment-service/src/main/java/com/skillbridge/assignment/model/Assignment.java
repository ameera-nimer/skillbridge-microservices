package com.skillbridge.assignment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "assignments")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    private Long programId;
    @NotNull
    private Long advisorId;
    @NotBlank
    private String title;
    private String description;
    private String requirements;
    @NotNull
    private LocalDateTime openAt;
    @NotNull
    private LocalDateTime dueAt;
    private Boolean published;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProgramId() { return programId; }
    public void setProgramId(Long v) { this.programId = v; }
    public Long getAdvisorId() { return advisorId; }
    public void setAdvisorId(Long v) { this.advisorId = v; }
    public String getTitle() { return title; }
    public void setTitle(String v) { this.title = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public String getRequirements() { return requirements; }
    public void setRequirements(String v) { this.requirements = v; }
    public LocalDateTime getOpenAt() { return openAt; }
    public void setOpenAt(LocalDateTime v) { this.openAt = v; }
    public LocalDateTime getDueAt() { return dueAt; }
    public void setDueAt(LocalDateTime v) { this.dueAt = v; }
    public Boolean getPublished() { return published; }
    public void setPublished(Boolean v) { this.published = v; }
}
