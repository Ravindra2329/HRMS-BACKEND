package com.example.hrms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "employees",
        indexes = {
                @Index(name="uk_employee_email", columnList="email", unique = true),
                @Index(name="uk_employee_employee_id", columnList="employee_id", unique = true)
        })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name="employee_id", nullable=false, length=32, unique=true)
    private String employeeId;

    @NotBlank
    @Column(nullable=false, length=120)
    private String name;

    @NotBlank @Email
    @Column(nullable=false, length=255, unique=true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name="account_status", nullable=false, length=20)
    private AccountStatus accountStatus = AccountStatus.PENDING;

    /** BCrypt hash */
    @NotBlank
    @Column(nullable=false, length=60)
    private String password;

    @Column(length=80)  private String department;
    @Column(length=80)  private String designation;
}
