package com.skillbridge.assignment.repository;

import com.skillbridge.assignment.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentId(Long id);
    List<Submission> findByTraineeId(Long id);
    Optional<Submission> findByAssignmentIdAndTraineeId(Long a, Long t);
}
