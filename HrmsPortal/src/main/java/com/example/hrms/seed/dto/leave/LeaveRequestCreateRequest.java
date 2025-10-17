// src/main/java/com/example/hrms/leaves/dto/LeaveRequestCreateRequest.java
package com.example.hrms.seed.dto.leave;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record LeaveRequestCreateRequest(
        @NotBlank String type,          // e.g. "casual"
        @NotNull LocalDate startDate,  // "yyyy-MM-dd"
        LocalDate endDate,             // optional; if null, equals startDate
        @NotBlank String reason
) {}
