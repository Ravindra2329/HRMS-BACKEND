package com.example.hrms.seed.dto.shifts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Body for PUT /api/shifts/assignments/{employeeId}/bulk */

public record BulkAssignRequest(
        @NotBlank String from,          // yyyy-MM-dd
        @NotBlank String to,            // yyyy-MM-dd
        @NotEmpty List<Integer> days,   // 0..6 (Sun..Sat)
        @NotNull Long shiftId
) {}
