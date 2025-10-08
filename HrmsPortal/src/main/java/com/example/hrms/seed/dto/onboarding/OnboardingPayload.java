package com.example.hrms.seed.dto.onboarding;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OnboardingPayload {
    private List<TaskDto> tasks;
}
