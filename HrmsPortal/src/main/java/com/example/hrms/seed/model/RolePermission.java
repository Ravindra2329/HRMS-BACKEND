package com.example.hrms.seed.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "role_permissions",
        uniqueConstraints = @UniqueConstraint(name="uk_role_module", columnNames = {"role","module_name"}))
@Getter @Setter
public class RolePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Role role;

    @Column(name = "module_name", nullable = false, length = 100)
    private String moduleName;

    @Column(name = "can_view", nullable = false)
    private boolean canView;

    @Column(name = "can_create", nullable = false)
    private boolean canCreate;

    @Column(name = "can_edit", nullable = false)
    private boolean canEdit;

    @Column(name = "can_remove", nullable = false)
    private boolean canRemove;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist @PreUpdate
    public void touch() { this.updatedAt = Instant.now(); }
}
