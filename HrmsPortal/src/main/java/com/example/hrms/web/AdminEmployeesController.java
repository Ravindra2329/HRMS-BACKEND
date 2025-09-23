package com.example.hrms.web;

import com.example.hrms.dto.InviteEmployeeRequest;
import com.example.hrms.dto.InviteEmployeeResponse;
import com.example.hrms.dto.NextIdPreview;
import com.example.hrms.service.InviteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/employees")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(
        origins = {"http://localhost:5173","http://127.0.0.1:5173","http://localhost:3000","http://127.0.0.1:3000"},
        allowCredentials = "true"
)
public class AdminEmployeesController {

    private final InviteService invite;

    @GetMapping("/next-id")
    public ResponseEntity<NextIdPreview> nextId() {
        return ResponseEntity.ok(invite.nextIdPreview());
    }

    @PostMapping("/invite")
    public ResponseEntity<InviteEmployeeResponse> invite(@RequestBody InviteEmployeeRequest req) {
        return ResponseEntity.ok(invite.invite(req));
    }
}
