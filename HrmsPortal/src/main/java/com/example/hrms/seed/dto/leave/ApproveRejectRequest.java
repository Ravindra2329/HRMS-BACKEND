package com.example.hrms.seed.dto.leave;

import jakarta.validation.constraints.NotBlank;

public record ApproveRejectRequest(
        @NotBlank String comment
) { }
