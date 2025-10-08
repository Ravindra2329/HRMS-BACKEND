package com.example.hrms.seed.controller;
import com.example.hrms.seed.dto.ActivateAccountRequest; import com.example.hrms.seed.model.*; import com.example.hrms.seed.repository.*; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.ResponseEntity; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*; import java.time.Instant;
@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor public class ActivationController {
 private final ActivationTokenRepository tokenRepo; private final EmployeeRepository empRepo; private final PasswordEncoder encoder;
 @PostMapping("/activate") public ResponseEntity<?> activate(@RequestParam("token") String token, @Valid @RequestBody ActivateAccountRequest req){
  ActivationToken t = tokenRepo.findByToken(token).orElse(null);
  if(t==null || t.getUsedAt()!=null || t.getExpiresAt().isBefore(Instant.now())) return ResponseEntity.status(400).body(java.util.Map.of("message","Invalid or expired activation token"));
  Employee e = t.getEmployee(); e.setPasswordHash(encoder.encode(req.getPassword())); e.setStatus(AccountStatus.ACTIVE); empRepo.save(e);
  t.setUsedAt(Instant.now()); tokenRepo.save(t);
  return ResponseEntity.ok(java.util.Map.of("ok", true, "message", "Account activated. You can sign in now."));
 }
}
