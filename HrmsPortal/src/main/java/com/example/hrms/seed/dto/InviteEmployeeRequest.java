package com.example.hrms.seed.dto;
import jakarta.validation.constraints.Email; import jakarta.validation.constraints.NotBlank; import lombok.Data;
@Data public class InviteEmployeeRequest {
 @NotBlank private String name; @NotBlank @Email private String email; @NotBlank private String role;
 @NotBlank private String department; @NotBlank private String designation; private String employeeId; // optional manual
}
