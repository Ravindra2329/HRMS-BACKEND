package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
 Optional<Employee> findByEmployeeId(String employeeId);

 // ✅ Add this to satisfy InvitationService
 Optional<Employee> findByEmail(String email);

 // Existing/handy variants
 Optional<Employee> findByEmailIgnoreCase(String email);
 Optional<Employee> findByEmailAndIdNot(String email, Long id);

 boolean existsByEmailIgnoreCase(String email);
 boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

 List<Employee> findTop100ByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrEmployeeIdContainingIgnoreCase(
         String name, String email, String employeeId
 );
 List<Employee> findAll();
}
