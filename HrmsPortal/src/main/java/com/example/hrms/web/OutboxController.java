package com.example.hrms.web;

import com.example.hrms.model.OutboxEmail;
import com.example.hrms.service.OutboxService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outbox")
@RequiredArgsConstructor
@CrossOrigin(
        origins = {"http://localhost:5173","http://127.0.0.1:5173","http://localhost:3000","http://127.0.0.1:3000"},
        allowCredentials = "true"
)
public class OutboxController {

    private final OutboxService outbox;

    /** Admin/HR: list all queued/sent outbox records */
    @GetMapping("/emails")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<List<OutboxEmail>> list() {
        return ResponseEntity.ok(outbox.listAll());
    }

    /** Admin/HR: resend activation — prefer employeeId, fallback to 'to' */
    @PostMapping("/resend")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<Map<String,String>> resend(@RequestBody ResendReq req) {
        if (req.getEmployeeId() != null && !req.getEmployeeId().isBlank()) {
            return ResponseEntity.ok(outbox.resendActivationForEmployee(req.getEmployeeId()));
        }
        if (req.getTo() != null && !req.getTo().isBlank()) {
            return ResponseEntity.ok(outbox.resendActivationToEmail(req.getTo()));
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Provide employeeId or to"));
    }

    @Data
    public static class ResendReq {
        private String employeeId;
        private String to;
    }
}
