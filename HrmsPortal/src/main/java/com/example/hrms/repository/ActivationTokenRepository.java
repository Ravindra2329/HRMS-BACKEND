package com.example.hrms.repository;

import com.example.hrms.model.ActivationPurpose;
import com.example.hrms.model.ActivationToken;
import com.example.hrms.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ActivationTokenRepository extends JpaRepository<ActivationToken, Long> {

    Optional<ActivationToken> findByToken(String token);

    List<ActivationToken> findAllByEmployeeAndPurpose(Employee employee, ActivationPurpose purpose);

    void deleteAllByPurposeAndExpiresAtBefore(ActivationPurpose purpose, Instant cutoff);

    void deleteAllByPurposeAndUsedAtBefore(ActivationPurpose purpose, Instant cutoff);
}
