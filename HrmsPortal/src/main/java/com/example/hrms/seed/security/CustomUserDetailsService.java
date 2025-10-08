package com.example.hrms.seed.security;

import com.example.hrms.seed.model.AccountStatus;
import com.example.hrms.seed.model.Employee;
import com.example.hrms.seed.model.Role;
import com.example.hrms.seed.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

 private final EmployeeRepository repo;

 @Override
 public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
  // Accept employeeId OR email
  Employee e = repo.findByEmployeeId(username)
          .orElseGet(() -> repo.findByEmailIgnoreCase(username).orElse(null));
  if (e == null) throw new UsernameNotFoundException("User not found: " + username);

  if (e.getStatus() != AccountStatus.ACTIVE) {
   throw new DisabledException("Account is not active");
  }

  Role role = e.getRole();
  var auth = new SimpleGrantedAuthority("ROLE_" + role.name());

  // IMPORTANT: use passwordHash from entity
  String hash = e.getPasswordHash();
  if (hash == null || hash.isBlank()) {
   // make it impossible to login; better to throw explicit exception
   throw new BadCredentialsException("No password set");
  }

  return new CustomUserDetails(
          e,
          username,          // same identifier used to login
          hash,              // BCrypt
          List.of(auth)
  );
 }
}
