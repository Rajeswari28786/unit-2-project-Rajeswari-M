package com.example.brainy_bee_kids_backend.controllers;
import com.example.brainy_bee_kids_backend.dto.GameResultRequest;
import com.example.brainy_bee_kids_backend.dto.GameResultResponse;
import com.example.brainy_bee_kids_backend.services.GameResultService;
import org.springframework.security.core.Authentication;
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
            @Valid @RequestBody GameResultRequest request,
            Authentication authentication) {

        GameResultResponse response =
                gameResultService.saveGameResult(
                        request,
                        authentication
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/kid/{kidId}")
    public ResponseEntity<List<GameResultResponse>> getGameResultsByKidId(
            @PathVariable Long kidId,
            Authentication authentication) {

        List<GameResultResponse> results =
                gameResultService.getGameResultsByKidId(
                        kidId,
                        authentication
                );

        return ResponseEntity.ok(results);
    }

    // Update an existing game result
    @PutMapping("/{resultId}")
    public ResponseEntity<GameResultResponse> updateGameResult(
            @PathVariable Long resultId,
            @Valid @RequestBody GameResultRequest request,
            Authentication authentication) {

        GameResultResponse response =
                gameResultService.updateGameResult(
                        resultId,
                        request,
                        authentication
                );

        return ResponseEntity.ok(response);
    }

    // Delete an existing game result
    @DeleteMapping("/{resultId}")
    public ResponseEntity<Void> deleteGameResult(
            @PathVariable Long resultId,
            Authentication authentication) {

        gameResultService.deleteGameResult(
                resultId,
                authentication
        );

        return ResponseEntity.noContent().build();
    }

}
