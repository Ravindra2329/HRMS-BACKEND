package com.example.hrms.repository;

import com.example.hrms.model.IdCounter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdCounterRepository extends JpaRepository<IdCounter, String> { }
