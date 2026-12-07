package com.example.brainy_bee_kids_backend.repositories;

import com.example.brainy_bee_kids_backend.models.ScreenTime;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScreenTimeRepository
        extends JpaRepository<ScreenTime, Long> {

    List<ScreenTime> findByKidKidId(Long kidId);

}
