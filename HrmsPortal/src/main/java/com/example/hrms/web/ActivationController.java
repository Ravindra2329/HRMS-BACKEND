package com.example.hrms.web;

import com.example.hrms.service.InviteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(
        origins = {"http://localhost:5173","http://127.0.0.1:5173","http://localhost:3000","http://127.0.0.1:3000"},
        allowCredentials = "true"
)
public class ActivationController {

    private final InviteService invite;

    @PostMapping("/activate")
    public ResponseEntity<?> activate(@RequestBody Map<String, String> body) {
        String token = body.getOrDefault("token", "").trim();
        String password = body.getOrDefault("password", "").trim();
        if (token.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Token and password are required"));
        }
        invite.activate(token, password);
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
