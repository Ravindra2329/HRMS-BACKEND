package com.example.hrms.seed.dto.onboarding;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TaskDto {
    private String id;
    private String title;
    private boolean done;
}
