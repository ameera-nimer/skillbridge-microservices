package com.skillbridge.program.repository;

import com.skillbridge.program.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface TrainingFieldRepository extends JpaRepository<TrainingField, Long> {
    List<TrainingField> findByNameContainingIgnoreCase(String q);
}
