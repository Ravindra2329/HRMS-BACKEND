package com.example.hrms.seed.service;

import com.example.hrms.seed.dto.employee.EmployeeListItemDto;
import com.example.hrms.seed.dto.employee.UpdateEmployeeRequest;
import com.example.hrms.seed.model.AccountStatus;
import com.example.hrms.seed.model.Employee;
import com.example.hrms.seed.model.Role;
import com.example.hrms.seed.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmployeeAdminService {

    private final EmployeeRepository repo;

    @Transactional(readOnly = true)
    public List<EmployeeListItemDto> list() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Employee::getEmployeeId))
                .map(this::toListDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeListItemDto> search(String q) {
        if (q == null || q.isBlank()) return list();
        var res = repo.findTop100ByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrEmployeeIdContainingIgnoreCase(q, q, q);
        return res.stream().map(this::toListDto).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeListItemDto get(Long id) {
        var e = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        return toListDto(e);
    }

    @Transactional
    public EmployeeListItemDto update(Long id, UpdateEmployeeRequest req) {
        var e = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        patchEntity(e, req);
        repo.save(e);
        return toListDto(e);
    }

    @Transactional
    public EmployeeListItemDto updateByEmployeeId(String employeeId, UpdateEmployeeRequest req) {
        var e = repo.findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        patchEntity(e, req);
        repo.save(e);
        return toListDto(e);
    }

    private void patchEntity(Employee e, UpdateEmployeeRequest req) {
        if (req.getName() != null && !req.getName().isBlank()) {
            e.setName(req.getName().trim());
        }
        if (req.getEmail() != null && !req.getEmail().isBlank()) {
            var email = req.getEmail().trim().toLowerCase(Locale.ROOT);
            var clash = repo.findByEmailAndIdNot(email, e.getId());
            if (clash.isPresent()) throw new IllegalArgumentException("Email already in use: " + email);
            e.setEmail(email);
        }
        if (req.getRole() != null && !req.getRole().isBlank()) {
            try { e.setRole(Role.valueOf(req.getRole().trim().toLowerCase(Locale.ROOT))); }
            catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Invalid role: " + req.getRole()); }
        }
        if (req.getDepartment() != null) e.setDepartment(req.getDepartment().trim());
        if (req.getDesignation() != null) e.setDesignation(req.getDesignation().trim());
        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            try { e.setStatus(AccountStatus.valueOf(req.getStatus().trim().toUpperCase(Locale.ROOT))); }
            catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Invalid status: " + req.getStatus()); }
        }
    }


    @Transactional
    public EmployeeListItemDto update(String employeeId, UpdateEmployeeRequest req) {
        var e = repo.findByEmployeeId(employeeId).orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        if (req.getName() != null && !req.getName().isBlank()) {
            e.setName(req.getName().trim());
        }
        if (req.getEmail() != null && !req.getEmail().isBlank()) {
            var email = req.getEmail().trim().toLowerCase(Locale.ROOT);
            var clash = repo.findByEmailAndIdNot(email, e.getId());
            if (clash.isPresent()) throw new IllegalArgumentException("Email already in use: " + email);
            e.setEmail(email);
        }
        if (req.getRole() != null && !req.getRole().isBlank()) {
            try { e.setRole(Role.valueOf(req.getRole().trim().toUpperCase(Locale.ROOT))); }
            catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Invalid role: " + req.getRole()); }
        }
        if (req.getDepartment() != null) e.setDepartment(req.getDepartment().trim());
        if (req.getDesignation() != null) e.setDesignation(req.getDesignation().trim());
        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            try { e.setStatus(AccountStatus.valueOf(req.getStatus().trim().toUpperCase(Locale.ROOT))); }
            catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Invalid status: " + req.getStatus()); }
        }

        repo.save(e);
        return toListDto(e);
    }

    @Transactional
    public void softDelete(Long id) {
        var e = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        e.setStatus(AccountStatus.INACTIVE);
        repo.save(e);
    }

    public EmployeeListItemDto toListDto(Employee e) {
        return EmployeeListItemDto.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .name(e.getName())
                .email(e.getEmail())
                .role(e.getRole() != null ? e.getRole().name().toLowerCase(Locale.ROOT) : null)
                .department(e.getDepartment())
                .designation(e.getDesignation())
                .status(e.getStatus() != null ? e.getStatus().name().toLowerCase(Locale.ROOT) : null)
                .build();
    }
}
