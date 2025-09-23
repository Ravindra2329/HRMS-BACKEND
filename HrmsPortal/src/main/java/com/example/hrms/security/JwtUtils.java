// src/main/java/com/example/hrms/security/JwtUtils.java
package com.example.hrms.security;

import com.example.hrms.model.Employee;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtils {

  private final Key key;
  private final long accessTtlMillis;
  private final long refreshTtlMillis;

  public JwtUtils(
          @Value("${app.jwt.secret}") String secret,
          @Value("${app.jwt.accessTtlMillis:900000}") long accessTtlMillis,      // 15m
          @Value("${app.jwt.refreshTtlMillis:604800000}") long refreshTtlMillis  // 7d
  ) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.accessTtlMillis = accessTtlMillis;
    this.refreshTtlMillis = refreshTtlMillis;
  }

  public String createAccessToken(Employee e) { return build(e, "access", accessTtlMillis); }
  public String createRefreshToken(Employee e) { return build(e, "refresh", refreshTtlMillis); }

  private String build(Employee e, String typ, long ttl) {
    Instant now = Instant.now();
    return Jwts.builder()
            .setSubject(e.getEmployeeId())
            .setIssuedAt(Date.from(now))
            .setExpiration(Date.from(now.plusMillis(ttl)))
            .addClaims(Map.of(
                    "typ", typ,
                    "employeeId", e.getEmployeeId(),
                    "email", e.getEmail(),
                    "name", e.getName(),
                    "role", e.getRole().name(),
                    "status", e.getAccountStatus().name()
            ))
            .signWith(key)
            .compact();
  }

  public Claims parseAllClaims(String token) {
    return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
  }
  public boolean isValid(String token) { try { parseAllClaims(token); return true; } catch (Exception e) { return false; } }
  public String getSubject(String token) { return parseAllClaims(token).getSubject(); }
  public String getType(String token) { Object v = parseAllClaims(token).get("typ"); return v == null ? null : String.valueOf(v); }
}
