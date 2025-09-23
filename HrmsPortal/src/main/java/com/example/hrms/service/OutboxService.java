package com.example.hrms.service;

import com.example.hrms.model.Employee;
import com.example.hrms.model.OutboxEmail;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.OutboxEmailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEmailRepository repo;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<OutboxEmail> listAll() {
        return repo.findAllByOrderByAtDesc();
    }

    @Transactional(readOnly = true)
    public List<OutboxEmail> recentForRecipient(String to, int limit) {
        if (limit <= 0) limit = 5;
        return repo.findByToIgnoreCaseOrderByAtDesc(to, PageRequest.of(0, limit)).getContent();
    }

    /** Queue an activation outbox row for a known employee */
    @Transactional
    public Map<String,String> queueActivationEmail(Employee e) {
        return queueActivationEmail(e.getEmail(), e.getEmployeeId(), e.getName());
    }

    /** Queue activation (by email only – fallback) */
    @Transactional
    public Map<String,String> queueActivationEmail(String to, String employeeId, String name) {
        String email = Optional.ofNullable(to).orElse("").trim();
        if (email.isBlank()) throw new RuntimeException("Recipient email required");

        String token = UUID.randomUUID().toString();
        String link  = "/activate?token=" + token;

        Map<String,Object> meta = new HashMap<>();
        meta.put("type", "activation");
        meta.put("token", token);
        if (employeeId != null && !employeeId.isBlank()) meta.put("employeeId", employeeId);
        if (name != null && !name.isBlank()) meta.put("name", name);

        String subject = "Your HRMS account activation link";
        String displayName = (name == null || name.isBlank()) ? "there" : name;
        String body = """
        Hello %s,

        Click the link below to activate your HRMS account:
        %s

        If you didn't request this, you can ignore this email.
        """.formatted(displayName, link);

        OutboxEmail row = OutboxEmail.builder()
                .to(email)
                .subject(subject)
                .body(body)
                .status("queued")
                .at(Instant.now())
                .meta(meta)
                .build();

        repo.save(row);
        return Map.of("message", "Activation email queued", "token", token);
    }

    /** Resend activation to employee by ID (preferred) */
    @Transactional
    public Map<String,String> resendActivationForEmployee(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) throw new RuntimeException("EmployeeId required");
        Employee e = employeeRepository.findByEmployeeIdIgnoreCase(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return queueActivationEmail(e);
    }

    /** Resend activation to raw email (legacy fallback) */
    @Transactional
    public Map<String,String> resendActivationToEmail(String to) {
        if (to == null || to.isBlank()) throw new RuntimeException("Recipient email required");
        return queueActivationEmail(to, null, null);
    }
}
