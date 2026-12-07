package com.example.brainy_bee_kids_backend.dto;

import java.time.LocalDateTime;

public class ScreenTimeResponse {

    private final Long screenTimeId;
    private final Long kidId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final Integer durationSeconds;

    public ScreenTimeResponse(
            Long screenTimeId,
            Long kidId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Integer durationSeconds) {

        this.screenTimeId = screenTimeId;
        this.kidId = kidId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationSeconds = durationSeconds;
    }

    public Long getScreenTimeId() {
        return screenTimeId;
    }

    public Long getKidId() {
        return kidId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }
}
