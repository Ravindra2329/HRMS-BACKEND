package com.example.hrms.seed.repository;
import com.example.hrms.seed.model.IdSequence; import org.springframework.data.jpa.repository.JpaRepository;
public interface IdSequenceRepository extends JpaRepository<IdSequence, String> { }
