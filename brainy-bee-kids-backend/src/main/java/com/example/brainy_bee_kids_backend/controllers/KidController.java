package com.example.brainy_bee_kids_backend.controllers;
import com.example.brainy_bee_kids_backend.dto.KidResponse;
import com.example.brainy_bee_kids_backend.services.KidService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.security.core.Authentication;
import com.example.brainy_bee_kids_backend.dto.KidLoginResponse;

@RestController
@RequestMapping("/api/kids")
@CrossOrigin(originPatterns = "http://localhost:*")
public class KidController {

    private final KidService kidService;

    public KidController(KidService kidService) {
        this.kidService = kidService;
    }

    // Get all kids belonging to a particular parent
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<KidResponse>> getKidsByParentId(
            @PathVariable Long parentId,
            Authentication authentication) {

        List<KidResponse> kids =
                kidService.getKidsByParentId(parentId, authentication);

        return ResponseEntity.ok(kids);
    }
    // Get kid by name for kids login
    @GetMapping("/search")
    public ResponseEntity<List<KidResponse>> getKidsByName(
            @RequestParam String fullName) {

        List<KidResponse> kids = kidService.getKidsByName(fullName);

        return ResponseEntity.ok(kids);
    }
    @PostMapping("/login")
    public ResponseEntity<KidLoginResponse> loginKid(
            @RequestBody KidResponse request) {

        KidLoginResponse kid =
                kidService.loginKid(request.getFullName());

        return ResponseEntity.ok(kid);
    }
}

