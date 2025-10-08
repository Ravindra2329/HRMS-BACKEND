package com.example.hrms.seed.security;

import com.example.hrms.seed.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

 private final SecretKey key;
 private final long accessMinutes;
 private final long refreshDays;

 public JwtService(AppProperties props) {
  this.key = Keys.hmacShaKeyFor(props.getJwtSecret().getBytes(StandardCharsets.UTF_8));
  this.accessMinutes = props.getAccessMinutes();
  this.refreshDays = props.getRefreshDays();
 }

 public String generateAccessToken(String subject, Map<String,Object> extraClaims) {
  Instant now = Instant.now();
  var b = Jwts.builder()
          .setSubject(subject)
          .claim("typ", "access")
          .setIssuedAt(Date.from(now))
          .setExpiration(Date.from(now.plus(accessMinutes, ChronoUnit.MINUTES)))
          .signWith(key);
  if (extraClaims != null && !extraClaims.isEmpty()) b.addClaims(extraClaims);
  return b.compact();
 }

 public String generateRefreshToken(String subject) {
  Instant now = Instant.now();
  return Jwts.builder()
          .setSubject(subject)
          .claim("typ", "refresh")
          .setIssuedAt(Date.from(now))
          .setExpiration(Date.from(now.plus(refreshDays, ChronoUnit.DAYS)))
          .signWith(key)
          .compact();
 }

 public Claims parse(String jwt) {
  return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
 }

 public String parseAccess(String token) {
  Claims c = parse(token);
  if (!"access".equals(String.valueOf(c.get("typ")))) {
   throw new IllegalArgumentException("Invalid token type");
  }
  return c.getSubject();
 }

 public String parseRefresh(String token) {
  Claims c = parse(token);
  if (!"refresh".equals(String.valueOf(c.get("typ")))) {
   throw new IllegalArgumentException("Invalid refresh token");
  }
  return c.getSubject();
 }
}
