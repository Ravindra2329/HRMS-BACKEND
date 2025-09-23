package com.example.hrms.service;

import com.example.hrms.dto.CreateEmployeeRequest;
import com.example.hrms.dto.EmployeeRowDto;
import com.example.hrms.dto.UpdateEmployeeRequest;
import com.example.hrms.model.AccountStatus;
import com.example.hrms.model.Employee;
import com.example.hrms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeesService {

    private final EmployeeRepository repo;
    private final PasswordEncoder encoder;
    private final OutboxService outbox; // 👈 inject

    /* ---------- Queries ---------- */

    @Transactional(readOnly = true)
    public List<EmployeeRowDto> list() {
        return repo.findAll().stream().map(EmployeeRowDto::of).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeRowDto getByEmployeeId(String employeeId) {
        return repo.findByEmployeeIdIgnoreCase(employeeId)
                .map(EmployeeRowDto::of)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    /* ---------- Commands ---------- */

    @Transactional
    public EmployeeRowDto create(CreateEmployeeRequest req) {
        if (repo.existsByEmployeeIdIgnoreCase(req.getEmployeeId())) {
            throw new RuntimeException("EmployeeId already exists");
        }
        if (repo.existsByEmailIgnoreCase(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Employee e = Employee.builder()
                .employeeId(req.getEmployeeId().trim())
                .name(req.getName().trim())
                .email(req.getEmail().trim())
                .role(req.getRole())
                .department(req.getDepartment())
                .designation(req.getDesignation())
                .accountStatus(AccountStatus.PENDING) // keep PENDING until activation completes
                .password(encoder.encode(req.getPassword()))
                .build();

        e = repo.save(e);

        // Queue activation email (best-effort — don't fail create if queueing fails)
        try {
            outbox.queueActivationEmail(e);
        } catch (Exception ignored) {
            // Optionally log a warning here
        }

        return EmployeeRowDto.of(e);
    }

    @Transactional
    public EmployeeRowDto update(String employeeId, UpdateEmployeeRequest req) {
        Employee e = repo.findByEmployeeIdIgnoreCase(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (req.getName() != null) e.setName(req.getName().trim());
        if (req.getEmail() != null) {
            String newEmail = req.getEmail().trim();
            if (!newEmail.equalsIgnoreCase(e.getEmail()) && repo.existsByEmailIgnoreCase(newEmail)) {
                throw new RuntimeException("Email already exists");
            }
            e.setEmail(newEmail);
        }
        if (req.getRole() != null) e.setRole(req.getRole());
        if (req.getDepartment() != null) e.setDepartment(req.getDepartment());
        if (req.getDesignation() != null) e.setDesignation(req.getDesignation());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            e.setPassword(encoder.encode(req.getPassword()));
        }

        return EmployeeRowDto.of(e);
    }

    @Transactional
    public void deactivate(String employeeId) {
        Employee e = repo.findByEmployeeIdIgnoreCase(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        e.setAccountStatus(AccountStatus.SUSPENDED);
    }

    @Transactional
    public void activate(String employeeId) {
        Employee e = repo.findByEmployeeIdIgnoreCase(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        e.setAccountStatus(AccountStatus.ACTIVE);
    }

    @Transactional
    public void deleteByEmployeeId(String employeeId) {
        Employee e = repo.findByEmployeeIdIgnoreCase(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        repo.delete(e);
    }

    @Transactional(readOnly = true)
    public EmployeeRowDto me(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) {
            throw new RuntimeException("Unauthenticated");
        }
        return repo.findByEmployeeIdIgnoreCase(employeeId)
                .map(EmployeeRowDto::of)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }
}
