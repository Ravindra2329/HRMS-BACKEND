package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.leave.LeaveRequest;
import com.example.hrms.seed.model.leave.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.Collection;

public interface LeaveRequestRepository extends
        JpaRepository<LeaveRequest, Long>,
        JpaSpecificationExecutor<LeaveRequest> {

    Page<LeaveRequest> findByForEmployeeIdOrderByCreatedAtDesc(String forEmployeeId, Pageable pageable);

    boolean existsByForEmployeeIdAndStatusInAndFromDateLessThanEqualAndToDateGreaterThanEqual(
            String forEmployeeId,
            Collection<LeaveStatus> statuses,
            LocalDate endInclusive,
            LocalDate startInclusive
    );
}
