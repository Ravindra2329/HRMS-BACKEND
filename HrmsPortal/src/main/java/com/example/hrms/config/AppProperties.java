package com.example.hrms.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Frontend frontend = new Frontend();
    private Activation activation = new Activation();
    private Mail mail = new Mail();
    private Cors cors = new Cors();

    @Data
    public static class Jwt {
        private String secret = "DevSecret_ChangeMe_AtLeast_32_Characters_Long";
        private long accessMinutes = 15;   // maps: app.jwt.accessMinutes
        private long refreshDays = 7;      // kept for future
    }

    @Data
    public static class Frontend {
        private String baseUrl = "http://localhost:5173"; // maps: app.frontend.base-url
    }

    @Data
    public static class Activation {
        private long ttlHours = 48; // maps: app.activation.ttl-hours
    }

    @Data
    public static class Mail {
        private String from = "no-reply@cye-hrms.local"; // app.mail.from
        private boolean enabled = true;                  // optional
    }

    @Data
    public static class Cors {
        private List<String> allowedOrigins =
                List.of("http://localhost:5173", "http://localhost:3000"); // app.cors.allowed-origins
        private boolean allowCredentials = true;                       // app.cors.allow-credentials
    }
}
