package com.example.hrms.seed.service;

import com.example.hrms.seed.dto.onboarding.OnboardingPayload;
import com.example.hrms.seed.model.OnboardingChecklist;
import com.example.hrms.seed.repository.OnboardingChecklistRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final OnboardingChecklistRepository repo;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public OnboardingPayload get(Long employeeId) {
        return repo.findByEmployeeId(employeeId)
                .map(row -> read(row.getJson()))
                .orElseGet(() -> new OnboardingPayload(null)); // client will seed defaults
    }

    @Transactional
    public OnboardingPayload save(Long employeeId, OnboardingPayload payload) {
        String json = write(payload);
        OnboardingChecklist row = repo.findByEmployeeId(employeeId)
                .orElseGet(() -> OnboardingChecklist.builder().employeeId(employeeId).build());
        row.setJson(json);
        repo.save(row);
        return read(json);
    }

    private OnboardingPayload read(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<OnboardingPayload>() {});
        } catch (Exception e) {
            // fallback to empty set if somehow corrupted
            return new OnboardingPayload(null);
        }
    }

    private String write(OnboardingPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload == null ? new OnboardingPayload(null) : payload);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid onboarding payload");
        }
    }
}
