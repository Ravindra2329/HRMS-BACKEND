package com.example.hrms.seed.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "shift_assignments",
        uniqueConstraints = @UniqueConstraint(name = "uk_shift_assign_emp_date", columnNames = {"employee_id","work_date"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShiftAssignment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, length = 64)
    private String employeeId;         // matches Employee.employeeId or your users.id used by FE

    @Column(name = "work_date", nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_template_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_shift_assign_template"))
    private ShiftTemplate template;
}
