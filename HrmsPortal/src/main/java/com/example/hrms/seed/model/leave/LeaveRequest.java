// src/main/java/com/example/hrms/leaves/LeaveRequest.java
package com.example.hrms.seed.model.leave;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "leave_requests",
        indexes = {
                @Index(name = "idx_leave_emp_created", columnList = "employeeId,createdAt"),
                @Index(name = "idx_leave_emp_dates", columnList = "employeeId,startDate,endDate")
        })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveRequest {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 40)
    private String employeeId; // e.g. "CT-092625102"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveType type;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Integer days; // inclusive count

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveStatus status;

    @Column(length = 40)
    private String approverId;

    @Column(length = 120)
    private String approverName;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    public void preInsert() {
        if (id == null) id = UUID.randomUUID().toString();
        if (status == null) status = LeaveStatus.defaultStatus();
        if (days == null && startDate != null && endDate != null) {
            days = (int) (endDate.toEpochDay() - startDate.toEpochDay()) + 1;
        }
    }
}
