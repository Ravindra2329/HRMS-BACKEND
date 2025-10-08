package com.example.hrms.seed.dto;
import com.example.hrms.seed.model.Role; import lombok.Builder; import lombok.Data;
@Data @Builder public class EmployeeDto {
 private Long id; private String employeeId; private String email; private String name; private Role role; private String department; private String designation; private String status;
}
