
package com.example.brainy_bee_kids_backend.dto;

import java.time.LocalDateTime;

public class GameResultResponse{

    private final Long resultId;
    private final Long kidId;
    private final String gameType;
    private final Integer score;
    private final Integer totalQuestions;
    private final LocalDateTime completedAt;

    public GameResultResponse(
            Long resultId,
            Long kidId,
            String gameType,
            Integer score,
            Integer totalQuestions,
            LocalDateTime completedAt) {

        this.resultId = resultId;
        this.kidId = kidId;
        this.gameType = gameType;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.completedAt = completedAt;
    }

    public Long getResultId() {
        return resultId;
    }

    public Long getKidId() {
        return kidId;
    }

    public String getGameType() {
        return gameType;
    }

    public Integer getScore() {
        return score;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}

