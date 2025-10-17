// src/main/java/com/example/hrms/leaves/LeaveController.java
package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.leave.LeaveRequestCreateRequest;
import com.example.hrms.seed.dto.leave.LeaveRequestDto;
import com.example.hrms.seed.dto.leave.PageResponse;
import com.example.hrms.seed.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService service;

    // GET /api/leaves/{employeeId}?page=0&size=500
    @GetMapping("/{employeeId}")
    @PreAuthorize("hasRole('EMPLOYEE')")

    public ResponseEntity<PageResponse<LeaveRequestDto>> listMine(
            @PathVariable String employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(service.listByEmployee(employeeId, page, size));
    }

    // POST /api/leaves/{employeeId}
    @PostMapping("/{employeeId}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<LeaveRequestDto> applyForEmployee(
            @PathVariable String employeeId,
            @Valid @RequestBody LeaveRequestCreateRequest body
    ) {
        return ResponseEntity.ok(service.createForEmployee(employeeId, body));
    }
}
