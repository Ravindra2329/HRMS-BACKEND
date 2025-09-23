package com.example.hrms.dto;

import lombok.Data;

@Data
public class ActivateRequest {
    private String token;
    private String password;
}
