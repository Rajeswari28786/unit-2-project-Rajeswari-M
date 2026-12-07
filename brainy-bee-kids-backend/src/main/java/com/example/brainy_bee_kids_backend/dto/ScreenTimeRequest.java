package com.example.brainy_bee_kids_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

public class ScreenTimeRequest {

    @NotNull
    @Positive
    private Long kidId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @NotNull
    @PositiveOrZero
    private Integer durationSeconds;

    public ScreenTimeRequest() {}

    // Getters and setters
}