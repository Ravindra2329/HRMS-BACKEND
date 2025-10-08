package com.example.hrms.seed.model;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter;
@Entity @Table(name="id_sequences") @Getter @Setter public class IdSequence {
 @Id @Column(length=50) private String name; @Column(nullable=false) private Long value;
}
