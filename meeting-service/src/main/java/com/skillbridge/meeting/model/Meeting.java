package com.skillbridge.meeting.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "meetings")
public class Meeting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    private Long traineeId;
    @NotNull
    private Long advisorId;
    @NotBlank
    private String topic;
    @NotNull @Future
    private LocalDateTime startTime;
    @NotNull @Min(15) @Max(240)
    private Integer durationMinutes;
    @Enumerated(EnumType.STRING)
    private MeetingStatus status;
    private String advisorNote;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTraineeId() { return traineeId; }
    public void setTraineeId(Long v) { this.traineeId = v; }
    public Long getAdvisorId() { return advisorId; }
    public void setAdvisorId(Long v) { this.advisorId = v; }
    public String getTopic() { return topic; }
    public void setTopic(String v) { this.topic = v; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime v) { this.startTime = v; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer v) { this.durationMinutes = v; }
    public MeetingStatus getStatus() { return status; }
    public void setStatus(MeetingStatus v) { this.status = v; }
    public String getAdvisorNote() { return advisorNote; }
    public void setAdvisorNote(String v) { this.advisorNote = v; }
}
