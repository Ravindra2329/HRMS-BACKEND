package com.example.hrms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class InviteEmployeeResponse {
    private String employeeId;
    private String email;
    private String activationLink; // nice to return for admin preview/testing
}
