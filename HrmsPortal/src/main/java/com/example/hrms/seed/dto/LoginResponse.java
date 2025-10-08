package com.example.hrms.seed.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;     // access token
    private EmployeeDto user; // basic profile
}
