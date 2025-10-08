package com.example.hrms.seed.dto.employee;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateEmployeeRequest {
    // NOTE: employeeId is READ-ONLY here (set during invite), don't allow changing

    @Size(min = 1, max = 200)
    private String name;

    @Email
    private String email;

    // one of admin/hr/manager/employee (case-insensitive)
    private String role;

    private String department;
    private String designation;

    // one of active/inactive/pending (case-insensitive)
    private String status;
}
