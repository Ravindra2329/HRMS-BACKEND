package com.example.hrms.seed.dto.attendance;

public record AttendanceReportRow(
        String employeeId,
        long present,
        long absent,
        long late,
        long leave,
        long workingDays,
        double rate
) {}
