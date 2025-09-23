package com.example.hrms;

import com.example.hrms.config.AppProperties;

import com.example.hrms.model.*;
import com.example.hrms.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({AppProperties.class})
public class HrmsApplication {
  public static void main(String[] args) {
    SpringApplication.run(HrmsApplication.class, args);
  }

  @Autowired
  EmployeeRepository repo;

  @Bean
  CommandLineRunner seed(PasswordEncoder encoder) {
    return args -> {
      if (repo.findByEmployeeIdIgnoreCase("CT-2329").isEmpty()) {
        Employee e = new Employee();
        e.setEmployeeId("CT-2329");
        e.setEmail("ravindraadmin@gmail.com");
        e.setName("Ravindra Admin");
        e.setRole(Role.ADMIN);
        e.setAccountStatus(AccountStatus.ACTIVE);
        e.setPassword(encoder.encode("2329"));
        repo.save(e);
      }
    };
  }
}
