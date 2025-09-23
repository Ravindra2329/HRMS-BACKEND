package com.example.hrms.repository;

import com.example.hrms.model.OutboxEmail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEmailRepository extends JpaRepository<OutboxEmail, Long> {

    List<OutboxEmail> findAllByOrderByAtDesc();

    Page<OutboxEmail> findByToIgnoreCaseOrderByAtDesc(String to, Pageable pageable);
}
