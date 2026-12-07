package com.example.brainy_bee_kids_backend.repositories;

import com.example.brainy_bee_kids_backend.models.GameResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameResultRepository
        extends JpaRepository<GameResult, Long> {

    List<GameResult> findByKidKidId(Long kidId);

}

