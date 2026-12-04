package com.skillbridge.meeting.repository;

import com.skillbridge.meeting.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    List<Meeting> findByAdvisorId(Long id);
    List<Meeting> findByTraineeId(Long id);
    List<Meeting> findByAdvisorIdAndStatusIn(Long advisorId, Collection<MeetingStatus> statuses);
    List<Meeting> findByTraineeIdAndStatusIn(Long traineeId, Collection<MeetingStatus> statuses);
}
