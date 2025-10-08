package com.example.hrms.seed.controller;

import com.example.hrms.seed.config.AppProperties;
import com.example.hrms.seed.dto.EmployeeDto;
import com.example.hrms.seed.dto.LoginRequest;
import com.example.hrms.seed.dto.LoginResponse;
import com.example.hrms.seed.model.Employee;
import com.example.hrms.seed.repository.EmployeeRepository;
import com.example.hrms.seed.security.AuthUser;
import com.example.hrms.seed.security.CustomUserDetails;
import com.example.hrms.seed.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_COOKIE = "HRMS_REFRESH";

    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final EmployeeRepository repo;
    private final AppProperties props;

    /* ---------------------- Cookie helpers ---------------------- */
    private void setRefreshCookie(HttpServletResponse res, String refreshJwt) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, refreshJwt)
                .httpOnly(true)
                .secure(false)      // dev over HTTP
                .sameSite("Lax")    // works with same-origin (via Vite proxy)
                .path("/")          // wide path
                .maxAge(Duration.ofDays(props.getRefreshDays()))
                .build();
        res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearRefreshCookie(HttpServletResponse res) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true).secure(false).sameSite("Lax")
                .path("/").maxAge(0).build();
        res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    /* --------------------------- Auth --------------------------- */

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req,
                                               HttpServletResponse res) {
        String principal = firstNonBlank(req.getUsername(), req.getEmployeeId()); // email or employeeId
        String password  = String.valueOf(req.getPassword());

        var authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(principal, password)
        );
        CustomUserDetails cud = (CustomUserDetails) authentication.getPrincipal();
        Employee e = cud.getEmployee();

        String access = jwt.generateAccessToken(e.getEmployeeId(), Map.of(
                "role", e.getRole().name(),
                "name", e.getName(),
                "email", e.getEmail()
        ));
        setRefreshCookie(res, jwt.generateRefreshToken(e.getEmployeeId())); // set/rotate

        return ResponseEntity.ok(LoginResponse.builder()
                .token(access)
                .user(EmployeeDto.builder()
                        .id(e.getId())
                        .employeeId(e.getEmployeeId())
                        .email(e.getEmail())
                        .name(e.getName())
                        .role(e.getRole())
                        .department(e.getDepartment())
                        .designation(e.getDesignation())
                        .status(e.getStatus().name())
                        .build())
                .build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) @Nullable String refresh,
            HttpServletResponse res) {

        if (refresh == null || refresh.isBlank()) return ResponseEntity.status(401).build();

        final String employeeId;
        try {
            employeeId = jwt.parseRefresh(refresh); // validates typ=refresh
        } catch (Exception ex) {
            return ResponseEntity.status(401).build();
        }

        Employee e = repo.findByEmployeeId(employeeId).orElse(null);
        if (e == null) return ResponseEntity.status(401).build();

        String access = jwt.generateAccessToken(e.getEmployeeId(), Map.of(
                "role", e.getRole().name(),
                "name", e.getName(),
                "email", e.getEmail()
        ));
        setRefreshCookie(res, jwt.generateRefreshToken(e.getEmployeeId())); // rotate

        return ResponseEntity.ok(LoginResponse.builder()
                .token(access)
                .user(EmployeeDto.builder()
                        .id(e.getId())
                        .employeeId(e.getEmployeeId())
                        .email(e.getEmail())
                        .name(e.getName())
                        .role(e.getRole())
                        .department(e.getDepartment())
                        .designation(e.getDesignation())
                        .status(e.getStatus().name())
                        .build())
                .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse res) {
        clearRefreshCookie(res);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<EmployeeDto> me(@AuthenticationPrincipal @Nullable Object principal) {
        final String username;
        if (principal instanceof CustomUserDetails cud) {
            username = cud.getUsername();
        } else if (principal instanceof AuthUser au) {
            username = au.getUsername();
        } else {
            return ResponseEntity.status(401).build();
        }
        if (username == null || username.isBlank()) return ResponseEntity.status(401).build();

        Employee e = repo.findByEmployeeId(username).orElse(null);
        if (e == null) e = repo.findByEmailIgnoreCase(username).orElse(null);
        if (e == null) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(EmployeeDto.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .email(e.getEmail())
                .name(e.getName())
                .role(e.getRole())
                .department(e.getDepartment())
                .designation(e.getDesignation())
                .status(e.getStatus().name())
                .build());
    }

    /* ------------------------- helpers ------------------------- */
    private static String firstNonBlank(String... vals) {
        if (vals == null) return "";
        for (String v : vals) if (v != null && !v.trim().isEmpty()) return v.trim();
        return "";
    }
}
