package com.example.hrms.seed.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    /** GET /api/settings → { "leave": { "entitlements": { "Casual": 12, "Sick": 10, ... } } } */
    @GetMapping
    public Map<String, Object> get() {
        return Map.of(
                "leave", Map.of(
                        "entitlements", Map.of(
                                "Casual", 12,
                                "Sick", 10,
                                "Earned", 12,
                                "Comp Off", 5,
                                "Maternity", 0,
                                "Paternity", 0,
                                "Unpaid", 0,
                                "Other", 0
                        )
                )
        );
    }
}
