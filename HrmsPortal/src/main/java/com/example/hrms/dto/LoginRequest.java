// src/main/java/com/example/hrms/dto/LoginRequest.java
package com.example.hrms.dto;

import lombok.Data;

@Data
public class LoginRequest {
    // Any one of these can be provided:
    private String username;   // email or employeeId
    private String email;
    private String employeeId;
    private String password;
}
