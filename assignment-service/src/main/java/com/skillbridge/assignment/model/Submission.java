package com.skillbridge.assignment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "submissions")
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    private Long assignmentId;
    @NotNull
    private Long traineeId;
    @NotBlank
    private String solutionUrl;
    private String notes;
    private LocalDateTime submittedAt;
    @Enumerated(EnumType.STRING)
    private SubmissionStatus status;
    private Double grade;
    private String feedback;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long v) { this.assignmentId = v; }
    public Long getTraineeId() { return traineeId; }
    public void setTraineeId(Long v) { this.traineeId = v; }
    public String getSolutionUrl() { return solutionUrl; }
    public void setSolutionUrl(String v) { this.solutionUrl = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { this.notes = v; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime v) { this.submittedAt = v; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus v) { this.status = v; }
    public Double getGrade() { return grade; }
    public void setGrade(Double v) { this.grade = v; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String v) { this.feedback = v; }
}
