package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.AttendanceEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceEntryRepository extends JpaRepository<AttendanceEntry, Long> {

    /** Query by the employee's business id (Employee.employeeId), not the PK */
    Optional<AttendanceEntry> findByEmployee_EmployeeIdAndDate(String employeeId, LocalDate date);

    List<AttendanceEntry> findByEmployee_EmployeeIdAndDateBetweenOrderByDateAsc(
            String employeeId, LocalDate start, LocalDate end);

    List<AttendanceEntry> findTop200ByEmployee_EmployeeIdAndDateGreaterThanEqualOrderByDateDesc(
            String employeeId, LocalDate since);
}
