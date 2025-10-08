package com.example.hrms.seed.security;

import com.example.hrms.seed.model.Employee;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class CustomUserDetails implements UserDetails {
 private final Employee employee;
 private final String username;       // email or employeeId (used for auth)
 private final String passwordHash;
 private final Collection<? extends GrantedAuthority> authorities;

 public CustomUserDetails(Employee employee, String username, String passwordHash,
                          Collection<? extends GrantedAuthority> authorities) {
  this.employee = employee;
  this.username = username;
  this.passwordHash = passwordHash;
  this.authorities = authorities;
 }

 public Employee getEmployee() { return employee; }

 @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
 @Override public String getPassword() { return passwordHash; }
 @Override public String getUsername() { return username; }
 @Override public boolean isAccountNonExpired() { return true; }
 @Override public boolean isAccountNonLocked() { return true; }
 @Override public boolean isCredentialsNonExpired() { return true; }
 @Override public boolean isEnabled() { return true; }
}
