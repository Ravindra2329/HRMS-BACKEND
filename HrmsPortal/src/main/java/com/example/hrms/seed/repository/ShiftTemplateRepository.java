package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.ShiftTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShiftTemplateRepository extends JpaRepository<ShiftTemplate, Long> {
    Optional<ShiftTemplate> findByCodeIgnoreCase(String code);
}
