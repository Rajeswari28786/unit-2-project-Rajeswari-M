package com.example.brainy_bee_kids_backend.controllers;

import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kids")
@CrossOrigin(origins = "http://localhost:5173")
public class KidController {

    private final KidRepository kidRepository;

    public KidController(KidRepository kidRepository) {
        this.kidRepository = kidRepository;
    }
}

