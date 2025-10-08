package com.example.hrms.seed.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwt;

    private static boolean isAuthPublic(@NonNull HttpServletRequest request) {
        // Skip ONLY the truly public auth endpoints; DO NOT skip /api/auth/me
        final String path = request.getServletPath();
        final String method = request.getMethod();
        if (path.equals("/api/ping") || path.startsWith("/error")) return true;

        // Public auth endpoints
        if (path.equals("/api/auth/login") && "POST".equalsIgnoreCase(method)) return true;
        if (path.equals("/api/auth/refresh") && "POST".equalsIgnoreCase(method)) return true;
        if (path.equals("/api/auth/logout") && "POST".equalsIgnoreCase(method)) return true;
        if (path.equals("/api/auth/activate") && "POST".equalsIgnoreCase(method)) return true;

        return false;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        if (isAuthPublic(request)) {
            chain.doFilter(request, response);
            return;
        }

        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            // No bearer → continue; endpoints that require auth will 401 later
            chain.doFilter(request, response);
            return;
        }

        String token = auth.substring(7);
        try {
            Claims c = jwt.parse(token);
            // Accept only ACCESS tokens here
            if (!"access".equals(String.valueOf(c.get("typ")))) {
                chain.doFilter(request, response);
                return;
            }

            String username = c.getSubject();     // employeeId in subject
            String role = (String) c.get("role"); // single role string
            var authorities = (role == null)
                    ? List.<SimpleGrantedAuthority>of()
                    : List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

            var principal = new AuthUser(username, (String) c.get("email"), authorities);
            var authToken = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authToken);
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            // fall through; controller/security will decide
        }

        chain.doFilter(request, response);
    }
}
