package com.example.brainy_bee_kids_backend.controllers;

import com.example.brainy_bee_kids_backend.dto.GameResultRequest;
import com.example.brainy_bee_kids_backend.dto.GameResultResponse;
import com.example.brainy_bee_kids_backend.services.GameResultService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game-results")
@CrossOrigin(originPatterns = "http://localhost:*")
public class GameResultController {

    private final GameResultService gameResultService;

    public GameResultController(GameResultService gameResultService) {
        this.gameResultService = gameResultService;
    }

    @PostMapping
    public ResponseEntity<GameResultResponse> saveGameResult(
            @Valid @RequestBody GameResultRequest request) {

        GameResultResponse response =
                gameResultService.saveGameResult(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/kid/{kidId}")
    public ResponseEntity<List<GameResultResponse>> getGameResultsByKidId(
            @PathVariable Long kidId) {

        List<GameResultResponse> results =
                gameResultService.getGameResultsByKidId(kidId);

        return ResponseEntity.ok(results);
    }
}
