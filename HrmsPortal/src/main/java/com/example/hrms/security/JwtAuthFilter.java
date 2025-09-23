package com.example.hrms.security;

import com.example.hrms.model.Employee;
import com.example.hrms.repository.EmployeeRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtUtils jwt;
  private final EmployeeRepository repo;

  public JwtAuthFilter(JwtUtils jwt, EmployeeRepository repo) {
    this.jwt = jwt;
    this.repo = repo;
  }

  @Override
  protected void doFilterInternal(
          HttpServletRequest request,
          HttpServletResponse response,
          FilterChain chain
  ) throws ServletException, IOException {

    String token = resolveToken(request);

    if (token != null && jwt.isValid(token)) {
      String employeeId = jwt.getSubject(token);
      Optional<Employee> empOpt = repo.findByEmployeeIdIgnoreCase(employeeId);
      if (empOpt.isPresent()) {
        Employee e = empOpt.get();
        var auth = new UsernamePasswordAuthenticationToken(
                e.getEmployeeId(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + e.getRole().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
      }
    }

    chain.doFilter(request, response);
  }

  private String resolveToken(HttpServletRequest req) {
    if (req.getCookies() != null) {
      for (Cookie c : req.getCookies()) {
        if ("HRMS_TOKEN".equals(c.getName())) {
          return c.getValue();
        }
      }
    }
    String h = req.getHeader(HttpHeaders.AUTHORIZATION);
    if (h != null && h.startsWith("Bearer ")) {
      return h.substring(7);
    }
    return null;
  }
}
