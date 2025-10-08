package com.example.hrms.seed.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

@Entity
@Table(name = "shift_templates",
        uniqueConstraints = @UniqueConstraint(name = "uk_shift_template_code", columnNames = "code"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShiftTemplate {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String code;                 // e.g., M, A, N, WFH

    @Column(length = 128)
    private String name;                 // display name

    @Column(name = "start_time")
    private LocalTime start;             // nullable (WFH etc.)

    @Column(name = "end_time")
    private LocalTime end;               // nullable

    @Column(length = 16)
    private String color;                // optional hex like #1976d2
}
