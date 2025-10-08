package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.OutboxEmail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxEmailRepository extends JpaRepository<OutboxEmail, UUID> {
    List<OutboxEmail> findTop200ByOrderByCreatedAtDesc();
    Optional<OutboxEmail> findByThreadKey(String threadKey);
}
