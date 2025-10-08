package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.OnboardingChecklist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OnboardingChecklistRepository extends JpaRepository<OnboardingChecklist, Long> {
    Optional<OnboardingChecklist> findByEmployeeId(Long employeeId);
    void deleteByEmployeeId(Long employeeId);
}
