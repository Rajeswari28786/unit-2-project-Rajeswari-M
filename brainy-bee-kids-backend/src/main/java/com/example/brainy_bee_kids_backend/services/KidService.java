package com.example.brainy_bee_kids_backend.services;
import com.example.brainy_bee_kids_backend.dto.KidResponse;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class KidService {

    private final KidRepository kidRepository;

    public KidService(KidRepository kidRepository) {
        this.kidRepository = kidRepository;
    }

    public List<KidResponse> getKidsByParentId(Long parentId) {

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

}

