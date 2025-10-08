package com.example.hrms.seed.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppProperties {

  @Value("${app.jwt.secret}")
  private String jwtSecret;

  @Value("${app.jwt.accessMinutes}")
  private long accessMinutes;

  @Value("${app.jwt.refreshDays:7}")
  private long refreshDays;

  @Value("${app.frontend.base-url}")
  private String frontendBaseUrl;

  @Value("${app.activation.ttl-hours:48}")
  private long activationTtlHours;

  @Value("${app.mail.from:no-reply@localhost}")
  private String mailFrom;

  @Value("${app.cors.allowed-origins:http://localhost:5173}")
  private String allowedOrigins;

  @Value("${app.cors.allow-credentials:true}")
  private boolean allowCredentials;

  public String getJwtSecret() { return jwtSecret; }
  public long getAccessMinutes() { return accessMinutes; }
  public long getRefreshDays() { return refreshDays; }
  public String getFrontendBaseUrl() { return frontendBaseUrl; }
  public long getActivationTtlHours() { return activationTtlHours; }
  public String getMailFrom() { return mailFrom; }
  public String getAllowedOrigins() { return allowedOrigins; }
  public boolean isAllowCredentials() { return allowCredentials; }
}
