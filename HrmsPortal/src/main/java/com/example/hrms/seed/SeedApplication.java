package com.example.hrms.seed;

import com.example.hrms.seed.model.AccountStatus;
import com.example.hrms.seed.model.Employee;
import com.example.hrms.seed.model.Role;
import com.example.hrms.seed.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@RequiredArgsConstructor
public class SeedApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeedApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(EmployeeRepository repo, PasswordEncoder encoder) {
        return args -> {
            // Seed one admin if not present
            if (repo.findByEmployeeId("CT-2329").isEmpty()) {
                Employee e = new Employee();
                e.setEmployeeId("CT-2329");
                e.setName("Ravindra Admin");
                e.setEmail("ravindraadmin@gmail.com");
                e.setRole(Role.admin); // keep as in your model
                e.setDesignation("Administrator");
                e.setDepartment("IT");
                e.setStatus(AccountStatus.ACTIVE);
                e.setPasswordHash(encoder.encode("2329"));
                repo.save(e);
            }
        };
    }
}
