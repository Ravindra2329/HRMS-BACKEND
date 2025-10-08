package com.example.hrms.seed.controller;

import com.example.hrms.seed.config.AppProperties;
import com.example.hrms.seed.model.*;
import com.example.hrms.seed.repository.*;
import com.example.hrms.seed.service.MailOutboxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.Email;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/outbox")
@RequiredArgsConstructor
public class OutboxController {

    private final OutboxEmailRepository outboxRepo;
    private final EmployeeRepository employeeRepo;
    private final ActivationTokenRepository tokenRepo;
    private final MailOutboxService mailOutbox;
    private final AppProperties props;
    private final ObjectMapper om = new ObjectMapper();

    @GetMapping("/emails")
    public ResponseEntity<List<Map<String, Object>>> listEmails() {
        var list = outboxRepo.findTop200ByOrderByCreatedAtDesc();
        var out = new ArrayList<Map<String, Object>>(list.size());
        for (OutboxEmail e : list) {
            Map<String, Object> meta = null;
            try {
                if (e.getMetaJson() != null) meta = om.readValue(e.getMetaJson(), Map.class);
            } catch (Exception ignore) {}

            // Prefer lastSentAt for display; fallback to createdAt for old rows
            Instant when = (e.getLastSentAt() != null ? e.getLastSentAt() : e.getCreatedAt());

            out.add(Map.of(
                    "id", String.valueOf(e.getId()),
                    "to", e.getToEmail(),
                    "subject", e.getSubject(),
                    "body", e.getBody(),
                    "status", e.getStatus(),
                    "at", when != null ? when.toString() : null,
                    "attempts", e.getAttempts(),
                    "meta", meta
            ));
        }
        return ResponseEntity.ok(out);
    }

    @Data
    public static class ResendActivationRequest {
        private String employeeId;
        @Email private String to; // optional fallback
    }

    @PostMapping("/resend-activation")
    public ResponseEntity<?> resendActivation(@RequestBody ResendActivationRequest req) {
        Employee emp = null;

        if (req.getEmployeeId() != null && !req.getEmployeeId().isBlank()) {
            emp = employeeRepo.findByEmployeeId(req.getEmployeeId().trim()).orElse(null);
        } else if (req.getTo() != null && !req.getTo().isBlank()) {
            emp = employeeRepo.findByEmail(req.getTo().trim().toLowerCase()).orElse(null);
        }

        if (emp == null) {
            return ResponseEntity.status(404).body(Map.of("ok", false, "message", "Employee not found"));
        }

        // New activation token
        ActivationToken t = new ActivationToken();
        t.setToken(java.util.UUID.randomUUID().toString().replace("-", ""));
        t.setEmployee(emp);
        t.setExpiresAt(Instant.now().plusSeconds(props.getActivationTtlHours() * 3600));
        tokenRepo.save(t);

        String link = props.getFrontendBaseUrl() + "/activate?token=" + t.getToken();
        String subject = "Activate your CYE HRMS account (resend)";
        String body = "Hi " + emp.getName() + ",\n\n"
                + "Your Employee ID is: " + emp.getEmployeeId() + "\n"
                + "Use this link to activate your account:\n"
                + link + "\n\n"
                + "This link expires in " + props.getActivationTtlHours() + " hours.\n\n"
                + "— CYE HRMS";

        // Upsert by thread key "activation:<employeeId>"
        mailOutbox.sendAndRecord(
                emp.getEmail(), subject, body,
                Map.of(
                        "type", "activation",
                        "token", t.getToken(),
                        "employeeId", emp.getEmployeeId(),
                        "name", emp.getName()
                )
        );

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "message", "Activation email re-sent to " + emp.getEmail(),
                "employeeId", emp.getEmployeeId()
        ));
    }
}
