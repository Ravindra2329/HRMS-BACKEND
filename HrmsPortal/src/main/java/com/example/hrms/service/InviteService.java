package com.example.hrms.service;

import com.example.hrms.config.AppProperties;
import com.example.hrms.dto.InviteEmployeeRequest;
import com.example.hrms.dto.InviteEmployeeResponse;
import com.example.hrms.dto.NextIdPreview;
import com.example.hrms.model.*;
import com.example.hrms.repository.ActivationTokenRepository;
import com.example.hrms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InviteService {

    private final EmployeeRepository employees;
    private final ActivationTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final MailService mail;
    private final AppProperties props;
    private final IdGeneratorService idGen;

    private Role normalizeRole(String r) {
        if (r == null) return Role.EMPLOYEE;
        return switch (r.trim().toLowerCase(Locale.ROOT)) {
            case "admin" -> Role.ADMIN;
            case "hr" -> Role.HR;
            case "manager" -> Role.MANAGER;
            default -> Role.EMPLOYEE;
        };
    }

    private String buildActivationLink(String rawToken) {
        String base = props.getFrontend().getBaseUrl();
        if (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        return base + "/activate?token=" + rawToken;
    }

    private ActivationToken createToken(Employee e) {
        String raw = UUID.randomUUID().toString().replace("-", "");
        long ttlHours = props.getActivation().getTtlHours();
        ActivationToken t = ActivationToken.builder()
                .token(raw)
                .employee(e)
                .purpose(ActivationPurpose.ACTIVATE)
                .expiresAt(Instant.now().plus(ttlHours, ChronoUnit.HOURS))
                .createdAt(Instant.now()) // explicit for @Builder
                .build();
        return tokens.save(t);
    }

    /* ---------- API ---------- */

    @Transactional(readOnly = true)
    public NextIdPreview nextIdPreview() {
        return new NextIdPreview(idGen.peekNextEmployeeId());
    }

    @Transactional
    public InviteEmployeeResponse invite(InviteEmployeeRequest req) {
        if (employees.existsByEmailIgnoreCase(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        String employeeId = (req.getEmployeeId() != null && !req.getEmployeeId().isBlank())
                ? req.getEmployeeId().trim().toUpperCase(Locale.ROOT)
                : idGen.nextEmployeeId();

        if (employees.existsByEmployeeIdIgnoreCase(employeeId)) {
            throw new RuntimeException("EmployeeId already exists: " + employeeId);
        }

        Employee e = Employee.builder()
                .employeeId(employeeId)
                .name(req.getName().trim())
                .email(req.getEmail().trim().toLowerCase(Locale.ROOT))
                .role(normalizeRole(req.getRole()))
                .department(req.getDepartment())
                .designation(req.getDesignation())
                .accountStatus(AccountStatus.PENDING)
                .password(encoder.encode(UUID.randomUUID().toString()))
                .build();
        e = employees.save(e);

        ActivationToken token = createToken(e);
        String link = buildActivationLink(token.getToken());

        long ttlHours = props.getActivation().getTtlHours();
        String subject = "Activate your HRMS account";
        String body = """
        Hi %s,

        Your HRMS account has been created. Please activate it by setting a password:
        %s

        This link will expire in %d hours.

        — HRMS
        """.formatted(e.getName(), link, ttlHours);

        mail.send(e.getEmail(), subject, body);

        return new InviteEmployeeResponse(e.getEmployeeId(), e.getEmail(), link);
    }

    @Transactional
    public void activate(String token, String newPassword) {
        ActivationToken t = tokens.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired token"));

        if (t.isUsed() || t.isExpired() || t.getPurpose() != ActivationPurpose.ACTIVATE) {
            throw new RuntimeException("Invalid or expired token");
        }

        Employee e = t.getEmployee();
        e.setPassword(encoder.encode(newPassword));
        e.setAccountStatus(AccountStatus.ACTIVE);
        t.setUsedAt(Instant.now());
    }
}
