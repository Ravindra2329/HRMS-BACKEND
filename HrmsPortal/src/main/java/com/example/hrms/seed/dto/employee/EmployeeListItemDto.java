package com.example.hrms.seed.dto.employee;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class EmployeeListItemDto {
    Long id;
    String employeeId;
    String name;
    String email;
    String role;         // lowercase for UI: admin/hr/manager/employee
    String department;
    String designation;
    String status;       // active/inactive/pending (lowercase)
}
