package com.example.hrms.seed.service;

import com.example.hrms.seed.dto.shifts.ShiftAssignmentDto;
import com.example.hrms.seed.dto.shifts.ShiftTemplateDto;
import com.example.hrms.seed.model.ShiftAssignment;
import com.example.hrms.seed.model.ShiftTemplate;
import com.example.hrms.seed.repository.ShiftAssignmentRepository;
import com.example.hrms.seed.repository.ShiftTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftTemplateRepository tplRepo;
    private final ShiftAssignmentRepository asgRepo;

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    /* ---------- templates ---------- */

    public List<ShiftTemplateDto> listTemplates() {
        return tplRepo.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public ShiftTemplateDto createTemplate(ShiftTemplateDto dto) {
        ShiftTemplate t = new ShiftTemplate();
        t.setCode(Objects.requireNonNull(dto.code()).trim().toUpperCase());
        t.setName(Optional.ofNullable(dto.name()).orElse("").trim());
        t.setStart(parseTime(dto.start()));
        t.setEnd(parseTime(dto.end()));
        t.setColor(Optional.ofNullable(dto.color()).orElse(null));
        t = tplRepo.save(t);
        return toDto(t);
    }

    @Transactional
    public ShiftTemplateDto updateTemplate(Long id, ShiftTemplateDto dto) {
        ShiftTemplate t = tplRepo.findById(id).orElseThrow();
        if (dto.code() != null) t.setCode(dto.code().trim().toUpperCase());
        if (dto.name() != null) t.setName(dto.name().trim());
        if (dto.start() != null) t.setStart(parseTime(dto.start()));
        if (dto.end() != null) t.setEnd(parseTime(dto.end()));
        if (dto.color() != null) t.setColor(dto.color());
        return toDto(t);
    }

    @Transactional
    public void deleteTemplate(Long id) {
        tplRepo.deleteById(id);
    }

    private ShiftTemplateDto toDto(ShiftTemplate t) {
        return new ShiftTemplateDto(
                t.getId(),
                t.getCode(),
                t.getName(),
                formatTime(t.getStart()),
                formatTime(t.getEnd()),
                t.getColor()
        );
    }

    private static LocalTime parseTime(String s) {
        if (s == null || s.isBlank()) return null;
        return LocalTime.parse(s);
    }

    private static String formatTime(LocalTime t) {
        return t == null ? null : t.toString(); // default ISO "HH:mm:ss" ok for FE
    }

    /* ---------- assignments ---------- */

    public List<ShiftAssignmentDto> getAssignmentsByDate(LocalDate date) {
        return asgRepo.findByDate(date).stream().map(this::toDto).toList();
    }

    public List<ShiftAssignmentDto> getAssignmentsInRange(LocalDate from, LocalDate to) {
        return asgRepo.findByDateBetween(from, to).stream().map(this::toDto).toList();
    }

    @Transactional
    public ShiftAssignmentDto setAssignmentForDate(String employeeId, LocalDate date, Long shiftId) {
        ShiftTemplate tpl = tplRepo.findById(shiftId).orElseThrow();
        ShiftAssignment asg = asgRepo.findByEmployeeIdAndDate(employeeId, date)
                .orElse(ShiftAssignment.builder().employeeId(employeeId).date(date).build());
        asg.setTemplate(tpl);
        asg = asgRepo.save(asg);
        return toDto(asg);
    }

    @Transactional
    public int bulkAssign(String employeeId, LocalDate from, LocalDate to, List<Integer> days, Long shiftId) {
        ShiftTemplate tpl = tplRepo.findById(shiftId).orElseThrow();
        int createdOrUpdated = 0;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            int dow = d.getDayOfWeek().getValue() % 7; // Mon=1..Sun=7 -> 0..6 (Sun=0)
            // Convert to FE convention: Sun=0..Sat=6
            int feDow = (d.getDayOfWeek() == DayOfWeek.SUNDAY) ? 0 : d.getDayOfWeek().getValue();
            if (!days.contains(feDow)) continue;

            ShiftAssignment asg = asgRepo.findByEmployeeIdAndDate(employeeId, d)
                    .orElse(ShiftAssignment.builder().employeeId(employeeId).date(d).build());
            asg.setTemplate(tpl);
            asgRepo.save(asg);
            createdOrUpdated++;
        }
        return createdOrUpdated;
    }

    private ShiftAssignmentDto toDto(ShiftAssignment a) {
        return new ShiftAssignmentDto(
                a.getEmployeeId(),
                ISO.format(a.getDate()),
                a.getTemplate().getId()
        );
    }
}
