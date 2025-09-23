package com.example.hrms.dto;

import com.example.hrms.model.Employee;
import lombok.Value;

@Value
public class EmployeeRowDto {
    Long id;
    String employeeId;
    String name;
    String email;
    String role;
    String department;
    String designation;

    public static EmployeeRowDto of(Employee e) {
        return new EmployeeRowDto(
                e.getId(), e.getEmployeeId(), e.getName(), e.getEmail(),
                e.getRole().name(), e.getDepartment(), e.getDesignation()
        );
    }
}
