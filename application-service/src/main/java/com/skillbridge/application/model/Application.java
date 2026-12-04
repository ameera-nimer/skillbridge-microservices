package com.skillbridge.application.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "applications")
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull @Enumerated(EnumType.STRING)
    private ApplicantType applicantType;
    @NotNull
    private Long applicantId;
    @NotNull
    private Long programId;
    private String qualifications;
    private String skills;
    private String interests;
    private String documentsUrl;
    private String fieldOfExpertise;
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;
    private String decisionNote;
    private LocalDateTime submittedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ApplicantType getApplicantType() { return applicantType; }
    public void setApplicantType(ApplicantType v) { this.applicantType = v; }
    public Long getApplicantId() { return applicantId; }
    public void setApplicantId(Long v) { this.applicantId = v; }
    public Long getProgramId() { return programId; }
    public void setProgramId(Long v) { this.programId = v; }
    public String getQualifications() { return qualifications; }
    public void setQualifications(String v) { this.qualifications = v; }
    public String getSkills() { return skills; }
    public void setSkills(String v) { this.skills = v; }
    public String getInterests() { return interests; }
    public void setInterests(String v) { this.interests = v; }
    public String getDocumentsUrl() { return documentsUrl; }
    public void setDocumentsUrl(String v) { this.documentsUrl = v; }
    public String getFieldOfExpertise() { return fieldOfExpertise; }
    public void setFieldOfExpertise(String v) { this.fieldOfExpertise = v; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus v) { this.status = v; }
    public String getDecisionNote() { return decisionNote; }
    public void setDecisionNote(String v) { this.decisionNote = v; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime v) { this.submittedAt = v; }
}
