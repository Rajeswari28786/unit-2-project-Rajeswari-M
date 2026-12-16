
package com.example.brainy_bee_kids_backend.services;

import com.example.brainy_bee_kids_backend.dto.ScreenTimeRequest;
import com.example.brainy_bee_kids_backend.dto.ScreenTimeResponse;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.models.Parent;
import com.example.brainy_bee_kids_backend.models.ScreenTime;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import com.example.brainy_bee_kids_backend.repositories.ParentRepository;
import com.example.brainy_bee_kids_backend.repositories.ScreenTimeRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScreenTimeService {

    private final ScreenTimeRepository screenTimeRepository;
    private final KidRepository kidRepository;
    private final ParentRepository parentRepository;

    public ScreenTimeService(
            ScreenTimeRepository screenTimeRepository,
            KidRepository kidRepository,
            ParentRepository parentRepository) {

        this.screenTimeRepository = screenTimeRepository;
        this.kidRepository = kidRepository;
        this.parentRepository = parentRepository;
    }

    private boolean isParent(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_PARENT"));
    }

    private boolean isKid(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_KID"));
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
                        "You are not authorized to access this kid's screen time.");
            }

        } else if (isKid(authentication)) {

            Long authenticatedKidId;

            try {
                authenticatedKidId = Long.parseLong(authentication.getName());
            } catch (NumberFormatException exception) {
                throw new AccessDeniedException("Invalid kid identity.");
            }

            if (!authenticatedKidId.equals(kidId)) {
                throw new AccessDeniedException(
                        "A kid can only access their own screen time.");
            }

        } else {
            throw new AccessDeniedException("Unauthorized user role.");
        }

        return kid;
    }

    @Transactional
    public ScreenTimeResponse saveScreenTime(
            ScreenTimeRequest request,
            Authentication authentication) {

        Kid kid = verifyKidOwnership(request.getKidId(), authentication);

        if (request.getStartTime() == null
                || request.getEndTime() == null
                || !request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException(
                    "Invalid session start or end time.");
        }

        if (request.getDurationSeconds() == null
                || request.getDurationSeconds() <= 0) {
            throw new IllegalArgumentException(
                    "Duration must be greater than zero.");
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

    // Only parents can view screen-time history
    public List<ScreenTimeResponse> getScreenTimeByKidId(
            Long kidId,
            Authentication authentication) {

        if (!isParent(authentication)) {
            throw new AccessDeniedException(
                    "Only parents can view screen-time history.");
        }

        verifyKidOwnership(kidId, authentication);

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

    // Only parents can view total screen time
    public Long getTotalScreenTimeByKidId(
            Long kidId,
            Authentication authentication) {

        if (!isParent(authentication)) {
            throw new AccessDeniedException(
                    "Only parents can view total screen time.");
        }

        verifyKidOwnership(kidId, authentication);

        return screenTimeRepository.findByKidKidId(kidId)
                .stream()
                .mapToLong(ScreenTime::getDurationSeconds)
                .sum();
    }
}
