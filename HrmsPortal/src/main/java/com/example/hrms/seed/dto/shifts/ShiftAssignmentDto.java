package com.example.hrms.seed.dto.shifts;

public record ShiftAssignmentDto(
        String employeeId,
        String date,     // ISO yyyy-MM-dd
        Long shiftId
) {}
