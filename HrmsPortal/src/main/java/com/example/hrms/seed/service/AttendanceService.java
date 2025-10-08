package com.example.hrms.seed.service;

import com.example.hrms.seed.dto.attendance.AttendanceLogDto;
import com.example.hrms.seed.model.AttendanceEntry;
import com.example.hrms.seed.model.Employee;
import com.example.hrms.seed.repository.AttendanceRepository;
import com.example.hrms.seed.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepo;
    private final EmployeeRepository employeeRepo;

    private static final ZoneId ZONE = ZoneId.systemDefault();

    public AttendanceLogDto getToday(String employeeId) {
        LocalDate day = LocalDate.now(ZONE);
        AttendanceEntry e = attendanceRepo.findByEmployee_EmployeeIdAndDate(employeeId, day)
                .orElse(null);
        if (e == null) {
            return new AttendanceLogDto(employeeId, day.toString(), "absent", null, null, null, null);
        }
        return toDto(e);
    }

    public List<AttendanceLogDto> getHistory(String employeeId, int days) {
        LocalDate to = LocalDate.now(ZONE);
        LocalDate from = to.minusDays(Math.max(1, days - 1));
        return attendanceRepo.findByEmployee_EmployeeIdAndDateBetween(employeeId, from, to).stream()
                .sorted(Comparator.comparing(AttendanceEntry::getDate).reversed())
                .map(this::toDto)
                .toList();
    }

    public List<AttendanceLogDto> getByMonth(String employeeId, int year, int month) {
        LocalDate first = LocalDate.of(year, month, 1);
        LocalDate last = first.withDayOfMonth(first.lengthOfMonth());
        return attendanceRepo.findByEmployee_EmployeeIdAndDateBetween(employeeId, first, last).stream()
                .sorted(Comparator.comparing(AttendanceEntry::getDate))
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public AttendanceLogDto checkIn(String employeeId, String notes) {
        LocalDate day = LocalDate.now(ZONE);
        Instant now = Instant.now();

        Employee emp = employeeRepo.findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));

        AttendanceEntry entry = attendanceRepo.findByEmployee_EmployeeIdAndDate(employeeId, day)
                .orElseGet(() -> {
                    AttendanceEntry e = new AttendanceEntry();
                    e.setEmployee(emp);
                    e.setDate(day);
                    return e;
                });

        if (entry.getCheckOutAt() != null) {
            throw new IllegalStateException("Already completed for today.");
        }
        if (entry.getCheckInAt() != null) {
            throw new IllegalStateException("Already checked in and not checked out yet.");
        }

        entry.setCheckInAt(now);
        if (notes != null && !notes.isBlank()) {
            // keep employee notes clean (don’t persist “[ADMIN] …” style tags)
            String clean = notes.replaceAll("\\s*\\|\\s*\\[(ADMIN|SYSTEM|AUTO|HR)\\].*$", "");
            entry.setNotes(clean.trim());
        }

        AttendanceEntry saved = attendanceRepo.save(entry);
        return toDto(saved);
    }

    @Transactional
    public AttendanceLogDto checkOut(String employeeId, String notes) {
        LocalDate day = LocalDate.now(ZONE);
        Instant now = Instant.now();

        AttendanceEntry entry = attendanceRepo.findByEmployee_EmployeeIdAndDate(employeeId, day)
                .orElseThrow(() -> new IllegalStateException("No check-in found for today."));

        if (entry.getCheckOutAt() != null) {
            throw new IllegalStateException("Already checked out today.");
        }
        if (entry.getCheckInAt() == null) {
            throw new IllegalStateException("Cannot check out without checking in.");
        }

        entry.setCheckOutAt(now);
        long mins = Math.max(0, Duration.between(entry.getCheckInAt(), now).toMinutes());
        entry.setWorkMinutes((int) mins);

        if (notes != null && !notes.isBlank()) {
            entry.setNotes((entry.getNotes() == null || entry.getNotes().isBlank())
                    ? notes
                    : (entry.getNotes() + " " + notes));
        }

        AttendanceEntry saved = attendanceRepo.save(entry);
        return toDto(saved);
    }

    @Transactional
    public void updateTodayNotes(String employeeId, String notes) {
        LocalDate day = LocalDate.now(ZONE);
        AttendanceEntry entry = attendanceRepo.findByEmployee_EmployeeIdAndDate(employeeId, day)
                .orElseGet(() -> {
                    Employee emp = employeeRepo.findByEmployeeId(employeeId)
                            .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));
                    AttendanceEntry e = new AttendanceEntry();
                    e.setEmployee(emp);
                    e.setDate(day);
                    return e;
                });
        entry.setNotes(notes == null ? "" : notes);
        attendanceRepo.save(entry);
    }

    private AttendanceLogDto toDto(AttendanceEntry e) {
        String status = e.getCheckInAt() != null ? "present" : "absent";
        return new AttendanceLogDto(
                e.getEmployee().getEmployeeId(),
                e.getDate() != null ? e.getDate().toString() : null,
                status,
                e.getCheckInAt() != null ? e.getCheckInAt().toString() : null,
                e.getCheckOutAt() != null ? e.getCheckOutAt().toString() : null,
                e.getNotes(),
                e.getWorkMinutes()
        );
    }
}
