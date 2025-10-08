package com.example.hrms.seed.dto.shifts;

import jakarta.validation.constraints.NotNull;

/** Body for PUT /api/shifts/assignments/{employeeId}?date=YYYY-MM-DD */
public record SetAssignmentRequest(
        @NotNull Long shiftId
) {}
