package com.example.hrms.dto;

import com.example.hrms.model.Role;
import lombok.Data;

@Data
public class UpdateEmployeeRequest {
    private String name;
    private String email;
    private Role role;
    private String department;
    private String designation;
    /** If provided, will be re-encoded */

    private String password;
    private String status;
}
