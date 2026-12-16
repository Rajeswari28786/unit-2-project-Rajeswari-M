package com.example.brainy_bee_kids_backend.controllers;
import com.example.brainy_bee_kids_backend.dto.ParentRegistration;
import com.example.brainy_bee_kids_backend.dto.ParentRegistrationResponse;
import com.example.brainy_bee_kids_backend.dto.ParentLoginRequest;
import com.example.brainy_bee_kids_backend.dto.ParentLoginResponse;
import com.example.brainy_bee_kids_backend.models.Parent;
import com.example.brainy_bee_kids_backend.services.ParentService;
import com.example.brainy_bee_kids_backend.security.JWTUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parents")
@CrossOrigin(originPatterns = "http://localhost:*")
public class ParentController {

    private final ParentService parentService;
    private final JWTUtil jwtUtil;

    public ParentController(
            ParentService parentService,
            JWTUtil jwtUtil) {
        this.parentService = parentService;
        this.jwtUtil = jwtUtil;
    }

    // Parent Registration
    @PostMapping("/register")
    public ResponseEntity<ParentRegistrationResponse> registerParent(
            @Valid @RequestBody ParentRegistration request) {

        Parent savedParent = parentService.registerParent(request);

        ParentRegistrationResponse response =
                new ParentRegistrationResponse(
                        savedParent.getParentId(),
                        savedParent.getFullName(),
                        savedParent.getEmail(),
                        request.getKidName(),
                        "Parent and kid registered successfully!"
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Parent Login
    // Parent Login
    @PostMapping("/login")
    public ResponseEntity<ParentLoginResponse> loginParent(
            @Valid @RequestBody ParentLoginRequest request) {

        Parent parent = parentService.loginParent(request);

        String token = jwtUtil.generateParentToken(parent.getEmail());

        ParentLoginResponse response = new ParentLoginResponse(
                parent.getParentId(),
                parent.getFullName(),
                parent.getEmail(),
                "Login successful!",
                token
        );

        return ResponseEntity.ok(response);
    }


}
