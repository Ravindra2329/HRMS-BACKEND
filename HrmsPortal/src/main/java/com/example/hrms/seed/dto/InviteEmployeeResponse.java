package com.example.hrms.seed.dto;
import lombok.Builder; import lombok.Data; @Data @Builder public class InviteEmployeeResponse {
 private String employeeId; private String activationLink; private String message;
}
