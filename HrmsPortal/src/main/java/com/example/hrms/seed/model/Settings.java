package com.example.hrms.seed.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity @Table(name = "settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Settings {
    @Id
    private Long id; // singleton row (e.g., 1)

    // store entitlements as simple map via ElementCollection
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name="settings_entitlements", joinColumns=@JoinColumn(name="settings_id"))
    @MapKeyColumn(name = "leave_type")
    @Column(name = "days")
    private Map<String, Integer> entitlements = new LinkedHashMap<>();
}
