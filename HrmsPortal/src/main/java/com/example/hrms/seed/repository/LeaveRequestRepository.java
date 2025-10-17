// src/main/java/com/example/hrms/leaves/LeaveRequestRepository.java
package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.leave.LeaveRequest;
import com.example.hrms.seed.model.leave.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, String> {

    Page<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(String employeeId, Pageable pageable);

    // Check for overlapping ranges for a given employee (for PENDING/APPROVED)
    List<LeaveRequest> findByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String employeeId,
            List<LeaveStatus> statuses,
            LocalDate endDate,
            LocalDate startDate
    );
}
