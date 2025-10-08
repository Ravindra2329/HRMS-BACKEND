package com.example.hrms.seed.service;

import com.example.hrms.seed.config.AppProperties;
import com.example.hrms.seed.model.OutboxEmail;
import com.example.hrms.seed.repository.OutboxEmailRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MailOutboxService {

    private final JavaMailSender mailSender;
    private final OutboxEmailRepository outboxRepo;
    private final AppProperties props;
    private final ObjectMapper om = new ObjectMapper();

    public void sendAndRecord(String to, String subject, String body, Map<String, Object> meta) {
        // --- 1) Try to send ---------------------------------------------------
        String status = "SENT";
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(props.getMailFrom());
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception ex) {
            status = "FAILED";
        }

        // --- 2) Compute a stable threadKey (activation emails per-employee) ---
        String threadKey = null;
        try {
            if (meta != null) {
                Object type = meta.get("type");
                Object empId = meta.get("employeeId");
                if (type != null && "activation".equalsIgnoreCase(String.valueOf(type))
                        && empId != null && !String.valueOf(empId).isBlank()) {
                    threadKey = "activation:" + String.valueOf(empId).trim();
                }
            }
        } catch (Exception ignored) { }

        // --- 3) Upsert the outbox row ----------------------------------------
        try {
            String metaJson = meta != null ? om.writeValueAsString(meta) : null;
            OutboxEmail rec = null;

            if (threadKey != null) {
                rec = outboxRepo.findByThreadKey(threadKey).orElse(null);
            }

            if (rec == null) {
                rec = new OutboxEmail();
                rec.setThreadKey(threadKey);
                rec.setAttempts(1);
            } else {
                rec.setAttempts(Math.max(1, rec.getAttempts() + 1));
            }

            rec.setToEmail(to);
            rec.setSubject(subject);
            rec.setBody(body);
            rec.setStatus(status);
            rec.setLastSentAt(Instant.now());
            rec.setMetaJson(metaJson);

            outboxRepo.save(rec);
        } catch (Exception ignore) {
            // outbox persistence must not break the request
        }
    }
}
