package com.example.brainy_bee_kids_backend.controllers;

import com.example.brainy_bee_kids_backend.dto.KidResponse;
import com.example.brainy_bee_kids_backend.services.KidService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kids")
@CrossOrigin(origins = "http://localhost:5173")
public class KidController {

    private final KidService kidService;

    public KidController(KidService kidService) {
        this.kidService = kidService;
    }

    // Get all kids belonging to a particular parent
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<KidResponse>> getKidsByParentId(
            @PathVariable Long parentId) {

        List<KidResponse> kids =
                kidService.getKidsByParentId(parentId);

        return ResponseEntity.ok(kids);
    }
}

