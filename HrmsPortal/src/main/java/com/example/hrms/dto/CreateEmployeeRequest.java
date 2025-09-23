package com.example.hrms.dto;

import com.example.hrms.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateEmployeeRequest {
    @NotBlank private String employeeId;
    @NotBlank private String name;
    @NotBlank @Email private String email;
    private Role role = Role.EMPLOYEE;
    private String department;
    private String designation;
    /** Plain password, will be encoded by service */
    @NotBlank private String password;
}
