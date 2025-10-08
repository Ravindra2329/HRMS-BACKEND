package com.example.hrms.seed.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
 private String username;      // email or employeeId
 private String employeeId;    // optional alias
 @NotBlank
 private String password;
}
