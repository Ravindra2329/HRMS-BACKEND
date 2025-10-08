package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.leave.ApplyLeaveRequest;
import com.example.hrms.seed.dto.leave.LeaveResponse;
import com.example.hrms.seed.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.example.hrms.seed.service.LeaveService.toDto;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class EmployeeLeavesController {

    private final LeaveService service;

    /** GET /api/leaves → list MY leaves (employee) */
    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping
    public List<LeaveResponse> myLeaves(@AuthenticationPrincipal UserDetails principal,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "50") int size) {
        String empId = service.resolveEmployeeId(principal.getUsername());
        return service.getMinePage(empId, PageRequest.of(page, size))
                .map(LeaveService::toDto).getContent();
    }

    /** POST /api/leaves → apply self */
    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping
    public LeaveResponse apply(@AuthenticationPrincipal UserDetails principal,
                               @Valid @RequestBody ApplyLeaveRequest body) {
        String empId = service.resolveEmployeeId(principal.getUsername());
        return toDto(service.applySelf(empId, body));
    }

    /** GET /api/leaves/{id} → view one (owner) */
    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/{id}")
    public LeaveResponse getOne(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal) {
        var r = service.getById(id);
        String empId = service.resolveEmployeeId(principal.getUsername());
        if (!r.getForEmployeeId().equals(empId)) {
            throw new IllegalStateException("Not allowed");
        }
        return toDto(r);
    }

    /** DELETE /api/leaves/{id} → cancel my pending leave */
    @PreAuthorize("hasRole('EMPLOYEE')")
    @DeleteMapping("/{id}")
    public LeaveResponse cancel(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal) {
        String empId = service.resolveEmployeeId(principal.getUsername());
        return toDto(service.cancel(id, empId));
    }
}
