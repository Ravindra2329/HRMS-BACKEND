package com.example.hrms.seed.dto.leave;

import com.example.hrms.seed.model.leave.LeaveType;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Accepts either fromDate/toDate OR startDate/endDate from the client */
public record ApplyLeaveRequest(
        @NotNull LeaveType type,
        @NotNull @FutureOrPresent @JsonAlias("startDate") LocalDate fromDate,
        @NotNull @FutureOrPresent @JsonAlias("endDate")   LocalDate toDate,
        @NotBlank String reason
) { }
