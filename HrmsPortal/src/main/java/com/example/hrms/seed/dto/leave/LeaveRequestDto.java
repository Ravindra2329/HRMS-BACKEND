// src/main/java/com/example/hrms/leaves/dto/LeaveRequestDto.java
package com.example.hrms.seed.dto.leave;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record LeaveRequestDto(
        String id,
        String employeeId,
        String type,           // title case for your UI if you want; here keep enum name
        LocalDate startDate,
        LocalDate endDate,
        Integer days,
        String reason,
        String status,
        String approverName,
        OffsetDateTime createdAt
) {}
