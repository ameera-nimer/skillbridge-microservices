package com.skillbridge.program.repository;

import com.skillbridge.program.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface TrainingProgramRepository extends JpaRepository<TrainingProgram, Long> {
    List<TrainingProgram> findByAdvisorId(Long advisorId);
    List<TrainingProgram> findByFieldId(Long fieldId);
}
