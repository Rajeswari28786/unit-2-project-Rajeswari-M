package com.example.brainy_bee_kids_backend.controllers;

import com.example.brainy_bee_kids_backend.dto.ScreenTimeRequest;
import com.example.brainy_bee_kids_backend.dto.ScreenTimeResponse;
import com.example.brainy_bee_kids_backend.services.ScreenTimeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/screen-time")
@CrossOrigin(originPatterns = "http://localhost:*")
public class ScreenTimeController {

    private final ScreenTimeService screenTimeService;

    public ScreenTimeController(ScreenTimeService screenTimeService) {
        this.screenTimeService = screenTimeService;
    }

    @PostMapping
    public ResponseEntity<ScreenTimeResponse> saveScreenTime(
            @Valid @RequestBody ScreenTimeRequest request) {

        ScreenTimeResponse response =
                screenTimeService.saveScreenTime(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/kid/{kidId}")
    public ResponseEntity<List<ScreenTimeResponse>> getScreenTimeByKidId(
            @PathVariable Long kidId) {

        List<ScreenTimeResponse> screenTimes =
                screenTimeService.getScreenTimeByKidId(kidId);

        return ResponseEntity.ok(screenTimes);
    }

    @GetMapping("/kid/{kidId}/total")
    public ResponseEntity<Long> getTotalScreenTimeByKidId(
            @PathVariable Long kidId) {

        Long totalScreenTime =
                screenTimeService.getTotalScreenTimeByKidId(kidId);

        return ResponseEntity.ok(totalScreenTime);
    }
}
