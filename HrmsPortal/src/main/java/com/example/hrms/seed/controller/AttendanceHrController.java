package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.attendance.AttendanceLogDto;
import com.example.hrms.seed.dto.attendance.AttendanceReportRow;
import com.example.hrms.seed.service.AttendanceHrService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceHrController {

    private final AttendanceHrService service;

    // GET /api/attendance/reports?from=YYYY-MM-DD&to=YYYY-MM-DD&page=0&size=50&sort=rate,DESC
    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public Page<AttendanceReportRow> reports(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "employeeId,ASC") String sort
    ) {
        String[] parts = sort.split(",", 2);
        String sortProp = parts[0].trim();
        Sort.Direction dir = (parts.length > 1 && "DESC".equalsIgnoreCase(parts[1]))
                ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, Math.min(size, 200), Sort.by(dir, sortProp));
        return service.getReports(from, to, pageable);
    }

    // GET /api/attendance/{employeeId}/range?from=YYYY-MM-DD&to=YYYY-MM-DD
    @GetMapping("/{employeeId}/range")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public List<AttendanceLogDto> range(
            @PathVariable String employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.getRange(employeeId, from, to);
    }
}
