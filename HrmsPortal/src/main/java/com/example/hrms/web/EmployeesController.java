package com.example.hrms.web;

import com.example.hrms.dto.CreateEmployeeRequest;
import com.example.hrms.dto.EmployeeRowDto;
import com.example.hrms.dto.UpdateEmployeeRequest;
import com.example.hrms.service.EmployeesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@CrossOrigin(
        origins = {"http://localhost:5173","http://127.0.0.1:5173","http://localhost:3000","http://127.0.0.1:3000"},
        allowCredentials = "true"
)
public class EmployeesController {

    private final EmployeesService employees;

    /** Admin/HR: list all */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<List<EmployeeRowDto>> list() {
        return ResponseEntity.ok(employees.list());
    }

    /** Admin/HR: get by employeeId */
    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<EmployeeRowDto> getOne(@PathVariable String employeeId) {
        return ResponseEntity.ok(employees.getByEmployeeId(employeeId));
    }

    /** Any authenticated user: their own profile */
    @GetMapping("/me")
    public ResponseEntity<?> me(
            @org.springframework.security.core.annotation.AuthenticationPrincipal String employeeId
    ) {
        if (employeeId == null || employeeId.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(employees.me(employeeId));
    }

    /** Admin/HR: create */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<EmployeeRowDto> create(@Valid @RequestBody CreateEmployeeRequest req) {
        EmployeeRowDto created = employees.create(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{employeeId}")
                .buildAndExpand(created.getEmployeeId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Admin/HR: update */
    @PutMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<EmployeeRowDto> update(
            @PathVariable String employeeId,
            @Valid @RequestBody UpdateEmployeeRequest req) {
        return ResponseEntity.ok(employees.update(employeeId, req));
    }

    /** Admin/HR: activate */
    @PatchMapping("/{employeeId}/activate")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<Void> activate(@PathVariable String employeeId) {
        employees.activate(employeeId);
        return ResponseEntity.noContent().build();
    }

    /** Admin/HR: deactivate */
    @PatchMapping("/{employeeId}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<Void> deactivate(@PathVariable String employeeId) {
        employees.deactivate(employeeId);
        return ResponseEntity.noContent().build();
    }

    /** Admin only: delete */
    @DeleteMapping("/{employeeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String employeeId) {
        employees.deleteByEmployeeId(employeeId);
        return ResponseEntity.noContent().build();
    }
}
