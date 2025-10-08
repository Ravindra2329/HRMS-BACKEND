package com.example.hrms.seed.service;

import com.example.hrms.seed.dto.attendance.AttendanceLogDto;
import com.example.hrms.seed.dto.attendance.AttendanceReportRow;
import com.example.hrms.seed.model.AttendanceEntry;
import com.example.hrms.seed.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceHrService {

    private final AttendanceRepository repo;

    private static final ZoneId ZONE = ZoneId.systemDefault();
    private static final LocalTime LATE_AFTER = LocalTime.of(10, 0); // late if strictly after 10:00

    public Page<AttendanceReportRow> getReports(LocalDate from, LocalDate to, Pageable pageable) {
        // Query DISTINCT employee codes without sort (avoid pushing ORDER BY into scalar page)
        Pageable codesPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted());
        Page<String> empCodesPage = repo.findEmployeeCodesWithEntries(from, to, codesPageable);

        List<String> pageEmpCodes = empCodesPage.getContent();
        if (pageEmpCodes.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, empCodesPage.getTotalElements());
        }

        // Fetch entries for this page of employees in one go
        List<AttendanceEntry> entries = repo.findByEmployee_EmployeeIdInAndDateBetween(pageEmpCodes, from, to);

        // Group by employee code
        Map<String, List<AttendanceEntry>> byEmp = entries.stream()
                .collect(Collectors.groupingBy(e -> e.getEmployee().getEmployeeId()));

        long businessDays = countBusinessDays(from, to);

        List<AttendanceReportRow> rows = new ArrayList<>(pageEmpCodes.size());
        for (String empCode : pageEmpCodes) {
            List<AttendanceEntry> list = byEmp.getOrDefault(empCode, List.of());

            Map<LocalDate, AttendanceEntry> byDate = list.stream()
                    .collect(Collectors.toMap(
                            AttendanceEntry::getDate,
                            e -> e,
                            (a, b) -> a
                    ));

            long present = byDate.values().stream()
                    .filter(e -> e.getCheckInAt() != null)
                    .count();

            long late = byDate.values().stream()
                    .filter(e -> e.getCheckInAt() != null)
                    .filter(e -> LocalDateTime.ofInstant(e.getCheckInAt(), ZONE).toLocalTime().isAfter(LATE_AFTER))
                    .count();

            long leave = 0; // hook your leave integration here if available
            long workingDays = businessDays;
            long absent = Math.max(0, workingDays - present - leave);

            double numerator = present + 0.5 * late;
            double rate = workingDays > 0 ? (numerator / (double) workingDays) * 100.0 : 0.0;

            rows.add(new AttendanceReportRow(empCode, present, absent, late, leave, workingDays, rate));
        }

        // In-memory sort according to pageable Sort
        rows = sortInMemory(rows, pageable.getSort());
        return new PageImpl<>(rows, pageable, empCodesPage.getTotalElements());
    }

    public List<AttendanceLogDto> getRange(String employeeId, LocalDate from, LocalDate to) {
        return repo.findByEmployee_EmployeeIdAndDateBetween(employeeId, from, to).stream()
                .sorted(Comparator.comparing(AttendanceEntry::getDate))
                .map(this::toDto)
                .toList();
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

    private static long countBusinessDays(LocalDate startInclusive, LocalDate endInclusive) {
        if (endInclusive.isBefore(startInclusive)) return 0;
        long days = 0;
        for (LocalDate d = startInclusive; !d.isAfter(endInclusive); d = d.plusDays(1)) {
            DayOfWeek w = d.getDayOfWeek();
            if (w != DayOfWeek.SATURDAY && w != DayOfWeek.SUNDAY) days++;
        }
        return days;
    }

    private static List<AttendanceReportRow> sortInMemory(List<AttendanceReportRow> rows, Sort sort) {
        if (sort == null || sort.isUnsorted()) return rows;
        Comparator<AttendanceReportRow> cmp = null;

        for (Sort.Order o : sort) {
            Comparator<AttendanceReportRow> next = comparatorFor(o.getProperty());
            if (next == null) continue;
            if (o.isDescending()) next = next.reversed();
            cmp = (cmp == null) ? next : cmp.thenComparing(next);
        }
        if (cmp == null) return rows;
        return rows.stream().sorted(cmp).toList();
    }

    private static Comparator<AttendanceReportRow> comparatorFor(String prop) {
        return switch (prop) {
            case "employeeId"  -> Comparator.comparing(AttendanceReportRow::employeeId, Comparator.nullsLast(String::compareTo));
            case "present"     -> Comparator.comparingLong(AttendanceReportRow::present);
            case "absent"      -> Comparator.comparingLong(AttendanceReportRow::absent);
            case "late"        -> Comparator.comparingLong(AttendanceReportRow::late);
            case "leave"       -> Comparator.comparingLong(AttendanceReportRow::leave);
            case "workingDays" -> Comparator.comparingLong(AttendanceReportRow::workingDays);
            case "rate"        -> Comparator.comparingDouble(AttendanceReportRow::rate);
            default -> null;
        };
    }
}
