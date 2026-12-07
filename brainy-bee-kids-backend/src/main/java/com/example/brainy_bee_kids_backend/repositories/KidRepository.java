package com.example.brainy_bee_kids_backend.repositories;

import com.example.brainy_bee_kids_backend.models.Kid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KidRepository extends JpaRepository<Kid, Long> {

    List<Kid> findByParentParentId(Long parentId);

    List<Kid> findByFullNameContainingIgnoreCase(String fullName);
}

