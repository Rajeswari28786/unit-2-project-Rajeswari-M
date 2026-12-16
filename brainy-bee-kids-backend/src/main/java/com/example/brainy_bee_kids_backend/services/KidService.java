package com.example.brainy_bee_kids_backend.services;
import com.example.brainy_bee_kids_backend.dto.KidResponse;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import com.example.brainy_bee_kids_backend.models.Parent;
import com.example.brainy_bee_kids_backend.repositories.ParentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import com.example.brainy_bee_kids_backend.security.JWTUtil;
import com.example.brainy_bee_kids_backend.dto.KidLoginResponse;

@Service
public class KidService {

    private final KidRepository kidRepository;
    private final ParentRepository parentRepository;
    private final JWTUtil jwtUtil;
    public KidService(
            KidRepository kidRepository,
            ParentRepository parentRepository,
            JWTUtil jwtUtil) {
        this.kidRepository = kidRepository;
        this.parentRepository = parentRepository;
        this.jwtUtil = jwtUtil;
    }

    public List<KidResponse> getKidsByParentId(
            Long parentId,
            Authentication authentication) {

        Parent loggedInParent = parentRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException("Parent not found")
                );

        if (!loggedInParent.getParentId().equals(parentId)) {
            throw new AccessDeniedException(
                    "You are not authorized to access these kids"
            );
        }

        List<Kid> kids = kidRepository.findByParentParentId(parentId);

        return kids.stream()
                .map(kid -> new KidResponse(
                        kid.getKidId(),
                        kid.getFullName()
                ))
                .toList();
    }

    public List<KidResponse> getKidsByName(String fullName) {

        List<Kid> kids =
                kidRepository.findByFullNameContainingIgnoreCase(fullName);

        return kids.stream()
                .filter(kid -> kid.getFullName()
                        .equalsIgnoreCase(fullName.trim()))
                .map(kid -> new KidResponse(
                        kid.getKidId(),
                        kid.getFullName()
                ))
                .toList();
    }
    public KidLoginResponse loginKid(String fullName) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Kid name is required.");
        }

        List<Kid> kids =
                kidRepository.findByFullNameContainingIgnoreCase(
                        fullName.trim()
                );

        Kid kid = kids.stream()
                .filter(k -> k.getFullName()
                        .equalsIgnoreCase(fullName.trim()))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Kid not found.")
                );

        String token = jwtUtil.generateKidToken(kid.getKidId());

        return new KidLoginResponse(
                kid.getKidId(),
                kid.getFullName(),
                token
        );
    }
}

