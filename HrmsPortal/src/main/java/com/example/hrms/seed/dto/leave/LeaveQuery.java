package com.example.hrms.seed.dto.leave;

import com.example.hrms.seed.model.leave.LeaveStatus;
import com.example.hrms.seed.model.leave.LeaveType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record LeaveQuery(
        String employeeId,                  // optional filter for HR view
        LeaveStatus status,                 // optional
        LeaveType type,                     // optional
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
) { }
