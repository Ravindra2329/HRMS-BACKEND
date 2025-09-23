package com.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "id_counters")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IdCounter {

    @Id
    @Column(length = 16, nullable = false)
    private String segment; // e.g. MMddyy

    @Column(name = "counter_value", nullable = false)
    private Integer value;
}
