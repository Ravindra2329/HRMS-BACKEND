package com.example.hrms.seed.dto.leave;


import com.example.hrms.seed.model.leave.LeaveStatus;
import com.example.hrms.seed.model.leave.LeaveType;

import java.time.Instant;
import java.time.LocalDate;

public record LeaveResponse(
        Long id,
        String forEmployeeId,
        String requestedById,
        String requestedByRole, // EMPLOYEE or HR
        LeaveType type,
        LeaveStatus status,
        LocalDate fromDate,
        LocalDate toDate,
        int days,
        String reason,
        Instant createdAt
) { }
