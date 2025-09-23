// src/main/java/com/example/hrms/service/AuthService.java
package com.example.hrms.service;

import com.example.hrms.dto.AuthResponse;
import com.example.hrms.dto.LoginRequest;
import com.example.hrms.model.AccountStatus;
import com.example.hrms.model.Employee;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtils jwt;

    public record Tokens(String accessToken, String refreshToken) {}
    public record LoginResult(Tokens tokens, AuthResponse profile) {}

    private Employee findByAny(LoginRequest req) {
        String username = req.getUsername() == null ? "" : req.getUsername().trim();
        String email = req.getEmail() == null ? "" : req.getEmail().trim();
        String empId = req.getEmployeeId() == null ? "" : req.getEmployeeId().trim();
        if (!username.isEmpty()) {
            if (username.contains("@")) return repo.findByEmailIgnoreCase(username).orElse(null);
            return repo.findByEmployeeIdIgnoreCase(username).orElse(null);
        }
        if (!email.isEmpty()) return repo.findByEmailIgnoreCase(email).orElse(null);
        if (!empId.isEmpty()) return repo.findByEmployeeIdIgnoreCase(empId).orElse(null);
        return null;
    }

    @Transactional(readOnly = true)
    public LoginResult login(LoginRequest req) {
        Employee emp = findByAny(req);
        if (emp == null) throw new RuntimeException("User not found");
        if (emp.getAccountStatus() != AccountStatus.ACTIVE) throw new RuntimeException("Account not active");
        if (!encoder.matches(req.getPassword(), emp.getPassword())) throw new RuntimeException("Invalid credentials");

        String access = jwt.createAccessToken(emp);
        String refresh = jwt.createRefreshToken(emp);
        var profile = new AuthResponse(emp.getEmployeeId(), emp.getEmail(), emp.getName(), emp.getRole().name(), emp.getAccountStatus().name());
        return new LoginResult(new Tokens(access, refresh), profile);
    }

    @Transactional(readOnly = true)
    public Tokens refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) throw new RuntimeException("Missing refresh token");
        if (!jwt.isValid(refreshToken)) throw new RuntimeException("Invalid refresh token");
        if (!"refresh".equals(jwt.getType(refreshToken))) throw new RuntimeException("Wrong token type");
        String employeeId = jwt.getSubject(refreshToken);
        Employee emp = repo.findByEmployeeIdIgnoreCase(employeeId).orElseThrow(() -> new RuntimeException("User not found"));
        String newAccess = jwt.createAccessToken(emp);
        return new Tokens(newAccess, refreshToken); // keep same refresh (or rotate if you want)
    }

    @Transactional(readOnly = true)
    public AuthResponse meByEmployeeId(String employeeId) {
        Employee e = repo.findByEmployeeIdIgnoreCase(employeeId).orElseThrow(() -> new RuntimeException("Employee not found"));
        return new AuthResponse(e.getEmployeeId(), e.getEmail(), e.getName(), e.getRole().name(), e.getAccountStatus().name());
    }
}
