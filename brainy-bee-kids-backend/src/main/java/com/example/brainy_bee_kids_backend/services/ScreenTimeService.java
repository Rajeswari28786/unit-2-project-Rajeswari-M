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
import com.example.brainy_bee_kids_backend.models.Parent;
import com.example.brainy_bee_kids_backend.repositories.ParentRepository;
import org.springframework.security.access.AccessDeniedException;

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

    @Transactional
    public ScreenTimeResponse saveScreenTime(
            ScreenTimeRequest request) {

        Kid kid = kidRepository.findById(request.getKidId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Kid not found.")
                );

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

    public List<ScreenTimeResponse> getScreenTimeByKidId(
            Long kidId,
            String parentEmail) {

        verifyKidOwnership(kidId, parentEmail);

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

    public Long getTotalScreenTimeByKidId(Long kidId, String parentEmail) {

        verifyKidOwnership(kidId, parentEmail);

        return screenTimeRepository.findByKidKidId(kidId)
                .stream()
                .mapToLong(ScreenTime::getDurationSeconds)
                .sum();
    }
    private Kid verifyKidOwnership(
            Long kidId,
            String parentEmail) {

        Parent parent = parentRepository.findByEmail(parentEmail)
                .orElseThrow(() ->
                        new AccessDeniedException("Parent not found")
                );

        Kid kid = kidRepository.findById(kidId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Kid not found.")
                );

        if (!kid.getParent().getParentId().equals(parent.getParentId())) {
            throw new AccessDeniedException(
                    "You are not authorized to access this kid's screen time."
            );
        }

        return kid;
    }
}