package com.skillbridge.assignment.repository;

import com.skillbridge.assignment.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByProgramId(Long programId);
    List<Assignment> findByProgramIdAndPublishedTrue(Long programId);
}
