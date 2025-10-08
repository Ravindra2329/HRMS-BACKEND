package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.shifts.*;
import com.example.hrms.seed.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService service;

    /* ===== templates ===== */

    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public List<ShiftTemplateDto> listTemplates() {
        return service.listTemplates();
    }

    @PostMapping("/templates")
    @PreAuthorize("hasRole('ADMIN')")
    public ShiftTemplateDto createTemplate(@RequestBody @Valid ShiftTemplateDto dto) {
        return service.createTemplate(dto);
    }

    @PutMapping("/templates/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ShiftTemplateDto updateTemplate(@PathVariable Long id, @RequestBody ShiftTemplateDto dto) {
        return service.updateTemplate(id, dto);
    }

    @DeleteMapping("/templates/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteTemplate(@PathVariable Long id) {
        service.deleteTemplate(id);
    }

    /* ===== assignments ===== */

    @GetMapping("/assignments")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public List<ShiftAssignmentDto> getAssignmentsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return service.getAssignmentsByDate(date);
    }

    @GetMapping("/assignments/range")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public List<ShiftAssignmentDto> getAssignmentsInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.getAssignmentsInRange(from, to);
    }

    @PutMapping("/assignments/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ShiftAssignmentDto setAssignmentForDate(
            @PathVariable String employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestBody @Valid SetAssignmentRequest body
    ) {
        return service.setAssignmentForDate(employeeId, date, body.shiftId());
    }

    @PutMapping("/assignments/{employeeId}/bulk")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public Map<String, Object> bulkAssign(
            @PathVariable String employeeId,
            @RequestBody @Valid BulkAssignRequest req
    ) {
        LocalDate from;
        LocalDate to;
        try {
            from = LocalDate.parse(req.from());
            to   = LocalDate.parse(req.to());
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid 'from'/'to' (yyyy-MM-dd required)");
        }
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'to' cannot be before 'from'");
        }
        if (req.days() == null || req.days().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'days' must contain at least one day (0..6)");
        }
        int updated = service.bulkAssign(employeeId, from, to, req.days(), req.shiftId());
        return Map.of("updated", updated);
    }
}
