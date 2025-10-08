package com.example.hrms.seed.dto.shifts;

public record ShiftTemplateDto(
        Long id,
        String code,
        String name,
        String start,   // "HH:mm" or null
        String end,     // "HH:mm" or null
        String color
) {}
