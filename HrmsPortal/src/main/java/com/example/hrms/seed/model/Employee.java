package com.example.hrms.seed.model;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import org.hibernate.annotations.CreationTimestamp; import java.time.Instant;
@Entity @Table(name="employees", indexes={@Index(name="uk_emp_employee_id", columnList="employee_id", unique=true),@Index(name="uk_emp_email", columnList="email", unique=true)})
@Getter @Setter public class Employee {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="employee_id", nullable=false, unique=true, length=20) private String employeeId;
 @Column(nullable=false, length=255, unique=true) private String email;
 @Column(nullable=false, length=120) private String name;
 @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Role role;
 @Column(length=100) private String designation; @Column(length=100) private String department;
 @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private AccountStatus status = AccountStatus.PENDING;
 @Column(name="password_hash", length=255) private String passwordHash;
 @CreationTimestamp @Column(updatable=false) private Instant createdAt;
}
