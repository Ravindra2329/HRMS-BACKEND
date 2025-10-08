package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.attendance.AttendanceLogDto;
import com.example.hrms.seed.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService service;

    public record NotesBody(String notes) {}

    @GetMapping("/{employeeId}/today")
    @PreAuthorize("isAuthenticated()")
    public AttendanceLogDto today(@PathVariable String employeeId) {
        return service.getToday(employeeId);
    }

    @GetMapping("/{employeeId}/history")
    @PreAuthorize("isAuthenticated()")
    public List<AttendanceLogDto> history(@PathVariable String employeeId,
                                          @RequestParam(defaultValue = "14") int days) {
        return service.getHistory(employeeId, days);
    }

    @GetMapping("/{employeeId}/month/{year}/{month}")
    @PreAuthorize("isAuthenticated()")
    public List<AttendanceLogDto> byMonth(@PathVariable String employeeId,
                                          @PathVariable int year,
                                          @PathVariable int month) {
        return service.getByMonth(employeeId, year, month);
    }

    @PostMapping("/{employeeId}/check-in")
    @PreAuthorize("isAuthenticated()")
    public AttendanceLogDto checkIn(@PathVariable String employeeId,
                                    @RequestBody(required = false) NotesBody body) {
        return service.checkIn(employeeId, body != null ? body.notes() : null);
    }

    @PostMapping("/{employeeId}/check-out")
    @PreAuthorize("isAuthenticated()")
    public AttendanceLogDto checkOut(@PathVariable String employeeId,
                                     @RequestBody(required = false) NotesBody body) {
        return service.checkOut(employeeId, body != null ? body.notes() : null);
    }

    @PatchMapping("/{employeeId}/today/notes")
    @PreAuthorize("isAuthenticated()")
    public void updateTodayNotes(@PathVariable String employeeId,
                                 @RequestBody NotesBody body) {
        service.updateTodayNotes(employeeId, body != null ? body.notes() : "");
    }
}
