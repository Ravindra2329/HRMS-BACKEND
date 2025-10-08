package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.AttendanceEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.*;

public interface AttendanceRepository extends JpaRepository<AttendanceEntry, Long> {

    @Query("""
        select distinct e.employeeId
        from AttendanceEntry a join a.employee e
        where a.date between :from and :to
    """)
    Page<String> findEmployeeCodesWithEntries(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable  // pass PageRequest with Sort.unsorted()
    );

    List<AttendanceEntry> findByEmployee_EmployeeIdInAndDateBetween(
            Collection<String> employeeIds,
            LocalDate from,
            LocalDate to
    );

    List<AttendanceEntry> findByEmployee_EmployeeIdAndDateBetween(
            String employeeId,
            LocalDate from,
            LocalDate to
    );

    Optional<AttendanceEntry> findByEmployee_EmployeeIdAndDate(
            String employeeId,
            LocalDate date
    );
}
