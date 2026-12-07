package com.example.brainy_bee_kids_backend.repositories;
import com.example.brainy_bee_kids_backend.models.Parent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParentRepository extends JpaRepository<Parent, Long> {

    Optional<Parent> findByFullName(String fullName);
    Optional<Parent> findByEmail(String email);
    boolean existsByEmail(String email);
}

