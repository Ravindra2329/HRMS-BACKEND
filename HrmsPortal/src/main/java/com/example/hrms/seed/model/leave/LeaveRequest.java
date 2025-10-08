package com.example.hrms.seed.model.leave;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "leave_requests")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveRequest {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Whose leave this is
    @Column(nullable = false, length = 64)
    private String forEmployeeId;

    // Who created the request (self or HR user)
    @Column(nullable = false, length = 64)
    private String requestedById;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RequestSource requestedByRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private LeaveType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private LeaveStatus status;

    @Column(nullable = false)
    private LocalDate fromDate;

    @Column(nullable = false)
    private LocalDate toDate;

    @Column(nullable = false)
    private Integer days;

    @Column(length = 1000)
    private String reason;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
