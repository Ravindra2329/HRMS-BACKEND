package com.example.hrms.dto;

import lombok.Data;

@Data
public class InviteEmployeeRequest {
    private String employeeId;   // optional: manual code (e.g., CT-8154 or CT-062422115)
    private String name;
    private String email;
    private String role;         // admin|hr|manager|employee
    private String department;
    private String designation;
}
