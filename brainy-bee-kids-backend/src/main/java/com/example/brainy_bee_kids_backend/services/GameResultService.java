package com.example.brainy_bee_kids_backend.services;
import com.example.brainy_bee_kids_backend.dto.GameResultRequest;
import com.example.brainy_bee_kids_backend.dto.GameResultResponse;
import com.example.brainy_bee_kids_backend.models.GameResult;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.models.Parent;
import com.example.brainy_bee_kids_backend.repositories.GameResultRepository;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import com.example.brainy_bee_kids_backend.repositories.ParentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class GameResultService {

    private final GameResultRepository gameResultRepository;
    private final KidRepository kidRepository;
    private final ParentRepository parentRepository;

    public GameResultService(
            GameResultRepository gameResultRepository,
            KidRepository kidRepository,
            ParentRepository parentRepository) {

        this.gameResultRepository = gameResultRepository;
        this.kidRepository = kidRepository;
        this.parentRepository = parentRepository;
    }

    // Check whether the authenticated user is a parent
    private boolean isParent(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_PARENT"));
    }

    // Verify that the parent owns the kid or the kid is accessing their own record
    private Kid verifyKidOwnership(
            Long kidId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required.");
        }

        Kid kid = kidRepository.findById(kidId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Kid not found."));

        if (isParent(authentication)) {

            Parent parent = parentRepository.findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new AccessDeniedException("Parent not found."));

            if (!kid.getParent().getParentId()
                    .equals(parent.getParentId())) {
                throw new AccessDeniedException(
                        "You are not authorized to access this kid's records.");
            }

        } else if (authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_KID"))) {

            Long authenticatedKidId;

            try {
                authenticatedKidId = Long.parseLong(authentication.getName());
            } catch (NumberFormatException exception) {
                throw new AccessDeniedException("Invalid kid identity.");
            }

            if (!authenticatedKidId.equals(kidId)) {
                throw new AccessDeniedException(
                        "A kid can only access their own records.");
            }

        } else {
            throw new AccessDeniedException("Unauthorized user role.");
        }

        return kid;
    }

    @Transactional
    public GameResultResponse saveGameResult(
            GameResultRequest request,
            Authentication authentication) {

        Kid kid = verifyKidOwnership(request.getKidId(), authentication);

        if (request.getGameType() == null
                || request.getGameType().isBlank()) {
            throw new IllegalArgumentException("Game type is required.");
        }

        String gameType = request.getGameType().trim().toUpperCase();

        if (!List.of("QUIZ", "PUZZLE", "MEMORY").contains(gameType)) {
            throw new IllegalArgumentException("Invalid game type.");
        }

        if ("QUIZ".equals(gameType)) {
            if (request.getScore() == null
                    || request.getTotalQuestions() == null
                    || request.getTotalQuestions() <= 0
                    || request.getScore() < 0
                    || request.getScore() > request.getTotalQuestions()) {

                throw new IllegalArgumentException("Invalid quiz score.");
            }
        } else {
            if (request.getScore() != null
                    || request.getTotalQuestions() != null) {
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

    // Only parents can view their children's game history
    public List<GameResultResponse> getGameResultsByKidId(
            Long kidId,
            Authentication authentication) {

        if (!isParent(authentication)) {
            throw new AccessDeniedException(
                    "Only parents can view game history.");
        }

        verifyKidOwnership(kidId, authentication);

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

    // Validate game result details for update
    private void validateGameResult(GameResultRequest request) {

        if (request.getGameType() == null
                || request.getGameType().isBlank()) {
            throw new IllegalArgumentException("Game type is required.");
        }

        String gameType = request.getGameType().trim().toUpperCase();

        if (!List.of("QUIZ", "PUZZLE", "MEMORY").contains(gameType)) {
            throw new IllegalArgumentException("Invalid game type.");
        }

        if ("QUIZ".equals(gameType)) {

            if (request.getScore() == null
                    || request.getTotalQuestions() == null
                    || request.getTotalQuestions() <= 0
                    || request.getScore() < 0
                    || request.getScore() > request.getTotalQuestions()) {

                throw new IllegalArgumentException("Invalid quiz score.");
            }

        } else {

            if (request.getScore() != null
                    || request.getTotalQuestions() != null) {
                throw new IllegalArgumentException(
                        "Puzzle and memory results should not include a score.");
            }
        }
    }

    // Update an existing game result (Parent only)
    @Transactional
    public GameResultResponse updateGameResult(
            Long resultId,
            GameResultRequest request,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || !isParent(authentication)) {
            throw new AccessDeniedException(
                    "Only parents can update game results.");
        }

        GameResult result = gameResultRepository.findById(resultId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Game result not found."));

        Long existingKidId = result.getKid().getKidId();

        // Ensure the request does not transfer the result to another child
        if (!existingKidId.equals(request.getKidId())) {
            throw new AccessDeniedException(
                    "You cannot change the owner of a game result.");
        }

        // Verify that the authenticated parent owns this child
        verifyKidOwnership(existingKidId, authentication);

        validateGameResult(request);

        result.setGameType(request.getGameType().trim().toUpperCase());
        result.setScore(request.getScore());
        result.setTotalQuestions(request.getTotalQuestions());

        GameResult updatedResult = gameResultRepository.save(result);

        return new GameResultResponse(
                updatedResult.getResultId(),
                updatedResult.getKid().getKidId(),
                updatedResult.getGameType(),
                updatedResult.getScore(),
                updatedResult.getTotalQuestions(),
                updatedResult.getCompletedAt()
        );
    }

    // Delete an existing game result (Parent only)
    @Transactional
    public void deleteGameResult(
            Long resultId,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || !isParent(authentication)) {
            throw new AccessDeniedException(
                    "Only parents can delete game results.");
        }

        GameResult result = gameResultRepository.findById(resultId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Game result not found."));

        // Verify that the authenticated parent owns this child
        verifyKidOwnership(result.getKid().getKidId(), authentication);

        gameResultRepository.delete(result);
    }

}
