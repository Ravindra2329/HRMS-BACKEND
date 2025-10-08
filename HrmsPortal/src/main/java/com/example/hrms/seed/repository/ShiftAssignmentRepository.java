package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, Long> {
    List<ShiftAssignment> findByDate(LocalDate date);
    List<ShiftAssignment> findByDateBetween(LocalDate from, LocalDate to);
    List<ShiftAssignment> findByEmployeeIdAndDateBetween(String employeeId, LocalDate from, LocalDate to);
    Optional<ShiftAssignment> findByEmployeeIdAndDate(String employeeId, LocalDate date);
}
