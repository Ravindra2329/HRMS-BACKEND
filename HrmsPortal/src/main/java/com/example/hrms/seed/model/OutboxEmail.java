package com.example.hrms.seed.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "outbox_emails",
        indexes = { @Index(name="idx_outbox_created", columnList = "created_at") },
        uniqueConstraints = { @UniqueConstraint(name = "uk_outbox_thread", columnNames = "thread_key") }
)
@Getter @Setter
public class OutboxEmail {

    @Id
    @GeneratedValue
    private UUID id;

    /** Stable key to upsert rows (e.g. "activation:CT-062422115") */
    @Column(name = "thread_key", length = 128, unique = true)
    private String threadKey;

    @Column(name="to_email", nullable = false, length = 255)
    private String toEmail;

    @Column(nullable = false, length = 255)
    private String subject;

    @Lob
    @Column(nullable = false)
    private String body;

    @Column(nullable = false, length = 40)
    private String status; // SENT / FAILED / QUEUED

    @CreationTimestamp
    @Column(name="created_at", updatable = false)
    private Instant createdAt;

    /** When this email was last sent (updates on resend) */
    @Column(name="last_sent_at")
    private Instant lastSentAt;

    /** Number of times we attempted to send this email */
    @Column(name="attempts")
    private int attempts = 0;

    /** JSON string (e.g. {"type":"activation","token":"...","employeeId":"...","name":"..."}) */
    @Lob
    @Column(name="meta_json")
    private String metaJson;
}
