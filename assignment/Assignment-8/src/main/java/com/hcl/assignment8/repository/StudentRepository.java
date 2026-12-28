package com.hcl.assignment8.repository;

import com.hcl.assignment8.model.StudentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for StudentEntity records.
 */
public interface StudentRepository extends JpaRepository<StudentEntity, Long> {

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    Optional<StudentEntity> findByRollNumberIgnoreCase(String rollNumber);
}
