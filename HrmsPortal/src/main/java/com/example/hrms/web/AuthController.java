package com.example.hrms.web;

import com.example.hrms.dto.LoginRequest;
import com.example.hrms.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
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
public class AuthController {

    private final AuthService auth;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        var result = auth.login(req);

        ResponseCookie access = ResponseCookie.from("HRMS_TOKEN", result.tokens().accessToken())
                .httpOnly(true).secure(false).sameSite("Lax").path("/").maxAge(15 * 60).build();
        ResponseCookie refresh = ResponseCookie.from("HRMS_REFRESH", result.tokens().refreshToken())
                .httpOnly(true).secure(false).sameSite("Lax").path("/api/auth").maxAge(7 * 24 * 60 * 60).build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, access.toString())
                .header(HttpHeaders.SET_COOKIE, refresh.toString())
                // return the key your frontend expects:
                .body(Map.of(
                        "user", result.profile(),
                        "accessToken", result.tokens().accessToken()
                ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = "HRMS_REFRESH", required = false) String refreshCookie) {
        var tokens = auth.refresh(refreshCookie);
        ResponseCookie access = ResponseCookie.from("HRMS_TOKEN", tokens.accessToken())
                .httpOnly(true).secure(false).sameSite("Lax").path("/").maxAge(15 * 60).build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, access.toString())
                .body(Map.of("accessToken", tokens.accessToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie access = ResponseCookie.from("HRMS_TOKEN", "")
                .httpOnly(true).secure(false).sameSite("Lax").path("/").maxAge(0).build();
        ResponseCookie refresh = ResponseCookie.from("HRMS_REFRESH", "")
                .httpOnly(true).secure(false).sameSite("Lax").path("/api/auth").maxAge(0).build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, access.toString())
                .header(HttpHeaders.SET_COOKIE, refresh.toString())
                .build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(
            @org.springframework.security.core.annotation.AuthenticationPrincipal String employeeId
    ) {
        if (employeeId == null || employeeId.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(auth.meByEmployeeId(employeeId));
    }
}
