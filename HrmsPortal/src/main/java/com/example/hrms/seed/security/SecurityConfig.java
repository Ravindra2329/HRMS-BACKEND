package com.example.hrms.seed.security;

import com.example.hrms.seed.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Security filter chain aligned to discovered controllers:
 *
 *  /api/auth/**                    (AuthController)                   -> PUBLIC
 *  /api/activation/**              (ActivationController)             -> PUBLIC
 *  /api/ping                       (PingController)                   -> PUBLIC (GET)
 *
 *  /api/employees/me               (EmployeeController)               -> AUTHENTICATED
 *  /api/onboarding/me              (OnboardingController)             -> AUTHENTICATED
 *
 *  /api/leaves/**                  (LeaveController)                  -> AUTHENTICATED
 *  /api/hr/leaves/**               (HrLeaveController)                -> HR/ADMIN
 *
 *  /api/attendance/**              (AttendanceController)             -> AUTHENTICATED
 *  /api/attendance/hr/**           (AttendanceHrController)           -> HR/ADMIN
 *  /api/attendance/admin/**        (AttendanceAdminController)        -> HR/ADMIN
 *
 *  /api/shifts/**                  (ShiftController)                   -> AUTHENTICATED (adjust if needed)
 *
 *  /api/employees/**               (AdminEmployeeController + others) -> HR/ADMIN (except /me above)
 *  /api/settings/**                (SettingsController)                -> HR/ADMIN
 *  /api/roles/**                   (RolesPermissionController)         -> HR/ADMIN
 *  /api/outbox/**                  (OutboxController)                  -> HR/ADMIN
 *  /api/onboarding/**              (OnboardingController)              -> HR/ADMIN (except /me above)
 *
 *  /swagger-ui/**, /v3/api-docs/**, /assets/**                        -> PUBLIC
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CustomUserDetailsService uds;
    private final AppProperties props;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();
        p.setUserDetailsService(uds);
        p.setPasswordEncoder(passwordEncoder());
        return p;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }

    @Bean
    public AuthenticationEntryPoint unauthorizedEntryPoint() {
        return (req, res, ex) -> {
            res.setStatus(401);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"unauthorized\"}");
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (req, res, ex) -> {
            res.setStatus(403);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"forbidden\"}");
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(unauthorizedEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler())
                )
                .authorizeHttpRequests(auth -> auth
                        // --- Preflight & health ---
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ping").permitAll()

                        // --- Public: auth & activation & docs/assets ---
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/activation/**",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/favicon.ico",
                                "/assets/**",
                                "/docs/**"
                        ).permitAll()

                        // --- “Self” endpoints: any authenticated user ---
                        // IMPORTANT: keep these BEFORE broader /api/employees/** and /api/onboarding/**
                        .requestMatchers(
                                "/api/employees/me",
                                "/api/onboarding/me"
                        ).authenticated()

                        // --- Employee-facing modules (authenticated) ---
                        .requestMatchers(
                                "/api/leaves/**",       // LeaveController
                                "/api/attendance/**",   // AttendanceController (employee)
                                "/api/shifts/**"        // ShiftController (view/assignments for self; tighten if needed)
                        ).authenticated()

                        // --- HR & Admin scopes ---
                        // HR area
                        .requestMatchers(
                                "/api/hr/**",           // HrLeaveController + other HR routes under /api/hr
                                "/api/attendance/hr/**" // AttendanceHrController
                        ).hasAnyRole("HR", "ADMIN")

                        // Admin/HR shared admin area
                        .requestMatchers(
                                "/api/attendance/admin/**", // AttendanceAdminController
                                "/api/admin/**",
                                "/api/outbox/**",
                                "/api/roles/**",
                                "/api/settings/**",
                                "/api/employees/**",        // AdminEmployeeController (+ other employee mgmt)
                                "/api/onboarding/**"        // OnboardingController (admin/hr flows; /me handled above)
                        ).hasAnyRole("ADMIN", "HR")

                        .requestMatchers("/api/leaves/**").authenticated()


                        // --- Everything else: authenticated by default ---
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        List<String> origins = Arrays.stream(props.getAllowedOrigins().split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
        cfg.setAllowedOrigins(origins.isEmpty() ? List.of("*") : origins);
        cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setExposedHeaders(List.of("Authorization","Location"));
        cfg.setAllowCredentials(props.isAllowCredentials());
        cfg.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/**", cfg);
        return src;
    }
}
