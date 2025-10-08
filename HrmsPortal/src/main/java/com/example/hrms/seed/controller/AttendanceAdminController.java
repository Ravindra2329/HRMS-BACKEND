package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.attendance.AttendanceLogDto;
import com.example.hrms.seed.model.AttendanceEntry;
import com.example.hrms.seed.model.Employee;
import com.example.hrms.seed.repository.AttendanceRepository;
import com.example.hrms.seed.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.*;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceAdminController {

    private final AttendanceRepository attendanceRepo;
    private final EmployeeRepository employeeRepo;

    public record MarkRequest(String date, String status) {}

    @PostMapping("/{employeeId}/mark")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public AttendanceLogDto mark(@PathVariable String employeeId,
                                 @RequestBody MarkRequest req) {
        LocalDate day = LocalDate.parse(req.date());
        String status = req.status() == null ? "" : req.status().trim().toLowerCase();

        Employee emp = employeeRepo.findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));

        AttendanceEntry entry = attendanceRepo.findByEmployee_EmployeeIdAndDate(employeeId, day)
                .orElseGet(() -> {
                    AttendanceEntry e = new AttendanceEntry();
                    e.setEmployee(emp);
                    e.setDate(day);
                    return e;
                });

        ZoneId Z = ZoneId.systemDefault();

        switch (status) {
            case "present" -> {
                if (entry.getCheckInAt() == null) {
                    entry.setCheckInAt(LocalDateTime.of(day, LocalTime.of(9, 0)).atZone(Z).toInstant());
                }
                // do not set checkOutAt here
            }
            case "absent" -> {
                entry.setCheckInAt(null);
                entry.setCheckOutAt(null);
                entry.setWorkMinutes(0);
            }
            case "leave" -> {
                entry.setCheckInAt(null);
                entry.setCheckOutAt(null);
                entry.setWorkMinutes(0);
            }
            default -> throw new IllegalArgumentException("Unsupported status: " + status);
        }

        AttendanceEntry saved = attendanceRepo.save(entry);

        return new AttendanceLogDto(
                saved.getEmployee().getEmployeeId(),
                saved.getDate() != null ? saved.getDate().toString() : null,
                status,
                saved.getCheckInAt() != null ? saved.getCheckInAt().toString() : null,
                saved.getCheckOutAt() != null ? saved.getCheckOutAt().toString() : null,
                saved.getNotes(),
                saved.getWorkMinutes()
        );
    }
}
