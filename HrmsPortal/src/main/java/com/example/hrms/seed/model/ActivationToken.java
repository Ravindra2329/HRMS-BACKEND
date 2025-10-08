package com.example.hrms.seed.model;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="activation_tokens", indexes={@Index(name="idx_token_expires", columnList="expires_at")})
@Getter @Setter public class ActivationToken {
 @Id @GeneratedValue private UUID id;
 @Column(nullable=false, unique=true, length=64) private String token;
 @ManyToOne(optional=false, fetch=FetchType.LAZY) private Employee employee;
 @Column(name="expires_at", nullable=false) private Instant expiresAt;
 @Column(name="used_at") private Instant usedAt;
}
