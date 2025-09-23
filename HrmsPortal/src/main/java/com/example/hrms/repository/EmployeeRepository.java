package com.example.hrms.repository;

import com.example.hrms.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /** Find employee by system-generated employee code (e.g., CT-2329) */
    Optional<Employee> findByEmployeeIdIgnoreCase(String employeeId);

    /** Find employee by email (case insensitive) */
    Optional<Employee> findByEmailIgnoreCase(String email);

    /** Check existence by employee code */
    boolean existsByEmployeeIdIgnoreCase(String employeeId);

    /** Check existence by email */
    boolean existsByEmailIgnoreCase(String email);
}
