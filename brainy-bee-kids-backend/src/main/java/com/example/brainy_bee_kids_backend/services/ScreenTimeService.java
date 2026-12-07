package com.example.brainy_bee_kids_backend.services;

import com.example.brainy_bee_kids_backend.dto.ScreenTimeRequest;
import com.example.brainy_bee_kids_backend.dto.ScreenTimeResponse;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.models.ScreenTime;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import com.example.brainy_bee_kids_backend.repositories.ScreenTimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScreenTimeService {

    private final ScreenTimeRepository screenTimeRepository;
    private final KidRepository kidRepository;

    public ScreenTimeService(
            ScreenTimeRepository screenTimeRepository,
            KidRepository kidRepository) {
        this.screenTimeRepository = screenTimeRepository;
        this.kidRepository = kidRepository;
    }

    @Transactional
    public ScreenTimeResponse saveScreenTime(ScreenTimeRequest request) {

        Kid kid = kidRepository.findById(request.getKidId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Kid not found."));

        if (request.getStartTime() == null ||
                request.getEndTime() == null ||
                !request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("Invalid session start or end time.");
        }

        if (request.getDurationSeconds() == null ||
                request.getDurationSeconds() <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero.");
        }

        ScreenTime screenTime = new ScreenTime();
        screenTime.setKid(kid);
        screenTime.setStartTime(request.getStartTime());
        screenTime.setEndTime(request.getEndTime());
        screenTime.setDurationSeconds(request.getDurationSeconds());

        ScreenTime savedScreenTime = screenTimeRepository.save(screenTime);

        return new ScreenTimeResponse(
                savedScreenTime.getScreenTimeId(),
                savedScreenTime.getKid().getKidId(),
                savedScreenTime.getStartTime(),
                savedScreenTime.getEndTime(),
                savedScreenTime.getDurationSeconds()
        );
    }

    public List<ScreenTimeResponse> getScreenTimeByKidId(Long kidId) {

        if (!kidRepository.existsById(kidId)) {
            throw new IllegalArgumentException("Kid not found.");
        }

        return screenTimeRepository.findByKidKidId(kidId)
                .stream()
                .map(screenTime -> new ScreenTimeResponse(
                        screenTime.getScreenTimeId(),
                        screenTime.getKid().getKidId(),
                        screenTime.getStartTime(),
                        screenTime.getEndTime(),
                        screenTime.getDurationSeconds()
                ))
                .toList();
    }

    public Long getTotalScreenTimeByKidId(Long kidId) {

        if (!kidRepository.existsById(kidId)) {
            throw new IllegalArgumentException("Kid not found.");
        }

        return screenTimeRepository.findByKidKidId(kidId)
                .stream()
                .mapToLong(ScreenTime::getDurationSeconds)
                .sum();
    }
}