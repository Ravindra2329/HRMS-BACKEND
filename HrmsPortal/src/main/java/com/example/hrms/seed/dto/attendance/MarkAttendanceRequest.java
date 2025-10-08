// src/main/java/com/example/hrms/seed/dto/attendance/MarkAttendanceRequest.java
package com.example.hrms.seed.dto.attendance;

public record MarkAttendanceRequest(
        String date,   // YYYY-MM-DD
        String status, // present | absent | leave
        String notes   // optional
) {}
