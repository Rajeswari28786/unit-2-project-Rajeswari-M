package com.example.brainy_bee_kids_backend.controllers;

import com.example.brainy_bee_kids_backend.repositories.ParentRepository;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/parents")
@CrossOrigin(origins = "http://localhost:5173")
public class ParentController {

    private final ParentRepository parentRepository;

    public ParentController(ParentRepository parentRepository) {
        this.parentRepository = parentRepository;
    }
}
