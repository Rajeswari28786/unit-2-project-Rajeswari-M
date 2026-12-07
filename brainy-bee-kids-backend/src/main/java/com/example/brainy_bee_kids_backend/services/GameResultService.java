package com.example.brainy_bee_kids_backend.services;

import com.example.brainy_bee_kids_backend.dto.GameResultRequest;
import com.example.brainy_bee_kids_backend.dto.GameResultResponse;
import com.example.brainy_bee_kids_backend.models.GameResult;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.repositories.GameResultRepository;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameResultService {

    private final GameResultRepository gameResultRepository;
    private final KidRepository kidRepository;

    public GameResultService(
            GameResultRepository gameResultRepository,
            KidRepository kidRepository) {
        this.gameResultRepository = gameResultRepository;
        this.kidRepository = kidRepository;
    }

    @Transactional
    public GameResultResponse saveGameResult(GameResultRequest request) {

        Kid kid = kidRepository.findById(request.getKidId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Kid not found."));

        String gameType = request.getGameType().trim().toUpperCase();

        if (!List.of("QUIZ", "PUZZLE", "MEMORY").contains(gameType)) {
            throw new IllegalArgumentException("Invalid game type.");
        }

        if ("QUIZ".equals(gameType)) {
            if (request.getScore() == null ||
                    request.getTotalQuestions() == null ||
                    request.getTotalQuestions() <= 0 ||
                    request.getScore() < 0 ||
                    request.getScore() > request.getTotalQuestions()) {
                throw new IllegalArgumentException("Invalid quiz score.");
            }
        } else {
            if (request.getScore() != null ||
                    request.getTotalQuestions() != null) {
                throw new IllegalArgumentException(
                        "Puzzle and memory results should not include a score.");
            }
        }

        GameResult result = new GameResult();
        result.setKid(kid);
        result.setGameType(gameType);
        result.setScore(request.getScore());
        result.setTotalQuestions(request.getTotalQuestions());

        GameResult savedResult = gameResultRepository.save(result);

        return new GameResultResponse(
                savedResult.getResultId(),
                savedResult.getKid().getKidId(),
                savedResult.getGameType(),
                savedResult.getScore(),
                savedResult.getTotalQuestions(),
                savedResult.getCompletedAt()
        );
    }

    public List<GameResultResponse> getGameResultsByKidId(Long kidId) {

        if (!kidRepository.existsById(kidId)) {
            throw new IllegalArgumentException("Kid not found.");
        }

        return gameResultRepository.findByKidKidId(kidId)
                .stream()
                .map(result -> new GameResultResponse(
                        result.getResultId(),
                        result.getKid().getKidId(),
                        result.getGameType(),
                        result.getScore(),
                        result.getTotalQuestions(),
                        result.getCompletedAt()
                ))
                .toList();
    }
}