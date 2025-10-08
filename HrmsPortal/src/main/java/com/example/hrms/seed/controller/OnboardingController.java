package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.onboarding.OnboardingPayload;
import com.example.hrms.seed.service.OnboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingService svc;

    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<OnboardingPayload> get(@PathVariable Long employeeId) {
        return ResponseEntity.ok(svc.get(employeeId));
    }

    @PutMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<OnboardingPayload> put(@PathVariable Long employeeId,
                                                 @RequestBody OnboardingPayload body) {
        return ResponseEntity.ok(svc.save(employeeId, body));
    }
}
