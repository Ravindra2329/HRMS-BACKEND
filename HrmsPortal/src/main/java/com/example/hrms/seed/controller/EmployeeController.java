package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.employee.EmployeeListItemDto;
import com.example.hrms.seed.dto.employee.UpdateEmployeeRequest;
import com.example.hrms.seed.model.Employee;
import com.example.hrms.seed.repository.EmployeeRepository;
import com.example.hrms.seed.security.CustomUserDetails;
import com.example.hrms.seed.service.EmployeeAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

 private final EmployeeRepository repo;
 private final EmployeeAdminService admin;

 // List (Admin/HR)
 @GetMapping
 public ResponseEntity<List<EmployeeListItemDto>> list() {
  return ResponseEntity.ok(admin.list());
 }

 // Search (Admin/HR)
 @GetMapping("/search")
 public ResponseEntity<List<EmployeeListItemDto>> search(@RequestParam("q") String q) {
  return ResponseEntity.ok(admin.search(q));
 }

 // Get by id (Admin/HR)
 @GetMapping("/{id}")
 public ResponseEntity<EmployeeListItemDto> get(@PathVariable Long id) {
  return ResponseEntity.ok(admin.get(id));
 }

 // Current user (any authenticated)
 @GetMapping("/me")
 public ResponseEntity<EmployeeListItemDto> me() {
  Authentication auth = SecurityContextHolder.getContext().getAuthentication();
  if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails cud)) {
   return ResponseEntity.status(401).build();
  }
  Employee e = cud.getEmployee();
  // inline map to list-item DTO format
  return ResponseEntity.ok(EmployeeListItemDto.builder()
          .id(e.getId())
          .employeeId(e.getEmployeeId())
          .name(e.getName())
          .email(e.getEmail())
          .role(e.getRole() == null ? null : e.getRole().name().toLowerCase())
          .department(e.getDepartment())
          .designation(e.getDesignation())
          .status(e.getStatus() == null ? null : e.getStatus().name().toLowerCase())
          .build());
 }
 // ------- PATCH by numeric id (matches your UI calls) ---------------------
 @PatchMapping("/{id}")
 @PreAuthorize("hasAnyRole('ADMIN','HR')")
 public ResponseEntity<EmployeeListItemDto> patchById(
         @PathVariable("id") Long id,
         @RequestBody UpdateEmployeeRequest req
 ) {
  return ResponseEntity.ok(admin.update(id, req));
 }

 // ------- PATCH by employeeId code (optional) -----------------------------
 @PatchMapping("/by-employee-id/{employeeId}")
 @PreAuthorize("hasAnyRole('ADMIN','HR')")
 public ResponseEntity<EmployeeListItemDto> patchByEmployeeId(
         @PathVariable String employeeId,
         @RequestBody UpdateEmployeeRequest req
 ) {
  return ResponseEntity.ok(admin.updateByEmployeeId(employeeId, req));
 }
}
