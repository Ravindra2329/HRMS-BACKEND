package com.example.hrms.seed.dto.attendance;

public record AttendanceLogDto(
        String employeeId,
        String date,        // ISO yyyy-MM-dd
        String status,      // present/absent/late/leave
        String checkInAt,   // ISO date-time or null
        String checkOutAt,  // ISO date-time or null
        String notes,
        Integer workMinutes
) {}
