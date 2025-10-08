package com.example.hrms.seed.controller;
import com.example.hrms.seed.dto.InviteEmployeeRequest; import com.example.hrms.seed.dto.InviteEmployeeResponse; import com.example.hrms.seed.service.InvitationService; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.ResponseEntity; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin/employees") @RequiredArgsConstructor public class AdminEmployeeController {
 private final InvitationService svc;
 @GetMapping("/next-id") @PreAuthorize("hasAnyRole('ADMIN','HR')") public ResponseEntity<?> previewNextId(){ String id=svc.previewNextEmployeeId(); return ResponseEntity.ok(java.util.Map.of("previewId", id)); }
 @PostMapping("/invite") @PreAuthorize("hasAnyRole('ADMIN','HR')") public ResponseEntity<InviteEmployeeResponse> invite(@Valid @RequestBody InviteEmployeeRequest req){ return ResponseEntity.ok(svc.invite(req)); }
}
