package com.example.hrms.model;

import com.example.hrms.util.JsonMapConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "outbox_emails")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OutboxEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "to_addr", nullable = false)
    private String to;

    @Column(nullable = false)
    private String subject;

    @Lob
    @Column(nullable = false)
    private String body;

    /** queued | sent | delivered | failed | bounce */
    @Column(nullable = false)
    private String status;

    /** queued timestamp */
    @Column(name = "queued_at", nullable = false)
    private Instant at;

    /** misc JSON (token, employeeId, name, type=activation, …) */
    @Convert(converter = JsonMapConverter.class)
    @Column(name = "meta_json", columnDefinition = "TEXT")
    private Map<String, Object> meta;
}
