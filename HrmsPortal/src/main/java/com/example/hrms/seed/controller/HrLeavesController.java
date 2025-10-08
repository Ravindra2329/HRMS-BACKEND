package com.example.hrms.seed.controller;

import com.example.hrms.seed.dto.leave.ApplyLeaveRequest;
import com.example.hrms.seed.dto.leave.LeaveQuery;
import com.example.hrms.seed.dto.leave.LeaveResponse;
import com.example.hrms.seed.model.leave.LeaveType;
import com.example.hrms.seed.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static com.example.hrms.seed.service.LeaveService.toDto;

@RestController
@RequestMapping("/api/hr/leaves")
@RequiredArgsConstructor
public class HrLeavesController {

    private final LeaveService service;

    /** GET /api/hr/leaves → return LIST (not Page) to match frontend usage */
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @GetMapping
    public List<LeaveResponse> list(LeaveQuery q, Pageable pageable) {
        return service.searchForHr(q, pageable).map(LeaveService::toDto).getContent();
    }

    /** POST /api/hr/leaves/apply → HR applies on behalf (matches frontend) */
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/apply")
    public LeaveResponse applyOnBehalfBody(@Valid @RequestBody HrApplyBody body,
                                           @AuthenticationPrincipal UserDetails principal) {
        String hrEmpId = service.resolveEmployeeId(principal.getUsername());
        var saved = service.applyOnBehalf(
                hrEmpId, body.employeeId(),
                new ApplyLeaveRequest(body.type(), body.startDate(), body.endDate(), body.reason())
        );
        return toDto(saved);
    }

    /** Alternative route also supported: POST /api/hr/leaves/{employeeId} */
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/{employeeId}")
    public LeaveResponse applyOnBehalfPath(@PathVariable String employeeId,
                                           @Valid @RequestBody ApplyLeaveRequest body,
                                           @AuthenticationPrincipal UserDetails principal) {
        String hrEmpId = service.resolveEmployeeId(principal.getUsername());
        return toDto(service.applyOnBehalf(hrEmpId, employeeId, body));
    }

    /** POST /api/hr/leaves/{id}/approve { remark } */
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/{id}/approve")
    public LeaveResponse approve(@PathVariable Long id,
                                 @RequestBody(required = false) RemarkBody body,
                                 @AuthenticationPrincipal UserDetails principal) {
        String approverId = service.resolveEmployeeId(principal.getUsername());
        return toDto(service.approve(id, approverId, body != null ? body.remark() : null));
    }

    /** POST /api/hr/leaves/{id}/reject { remark } */
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/{id}/reject")
    public LeaveResponse reject(@PathVariable Long id,
                                @RequestBody(required = false) RemarkBody body,
                                @AuthenticationPrincipal UserDetails principal) {
        String approverId = service.resolveEmployeeId(principal.getUsername());
        return toDto(service.reject(id, approverId, body != null ? body.remark() : null));
    }

    /** Bodies used by HR endpoints to match your frontend */
    public record HrApplyBody(String employeeId,
                              LeaveType type,
                              LocalDate startDate,
                              LocalDate endDate,
                              String reason) { }

    public record RemarkBody(String remark) { }
}
