package com.skillbridge.application.repository;

import com.skillbridge.application.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByApplicantId(Long id);
    List<Application> findByStatus(ApplicationStatus s);
    boolean existsByApplicantIdAndProgramIdAndStatusNot(Long a, Long p, ApplicationStatus s);
}
