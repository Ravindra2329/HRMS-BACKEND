// src/main/java/com/example/hrms/seed/controller/RolesPermissionController.java
package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.perm.PermissionDto;
import com.example.hrms.seed.service.RolesPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/roles-permissions")
@RequiredArgsConstructor
public class RolesPermissionController {

    private final RolesPermissionService svc;

    @GetMapping("/modules")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<List<String>> modules() {
        return ResponseEntity.ok(RolesPermissionService.MODULES);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<Map<String, Map<String, PermissionDto>>> all() {
        return ResponseEntity.ok(svc.getAll());
    }

    @GetMapping("/{role}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<Map<String, PermissionDto>> byRole(@PathVariable String role) {
        return ResponseEntity.ok(svc.getForRole(role));
    }

    @PutMapping("/{role}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<Map<String, PermissionDto>> save(@PathVariable String role,
                                                           @RequestBody Map<String, PermissionDto> matrix) {
        return ResponseEntity.ok(svc.saveForRole(role, matrix));
    }

    @PostMapping("/reset")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<Map<String, Map<String, PermissionDto>>> reset() {
        return ResponseEntity.ok(svc.resetAllToDefaults());
    }
}
