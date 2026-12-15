package com.example.brainy_bee_kids_backend.services;
import com.example.brainy_bee_kids_backend.dto.ParentRegistration;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.models.Parent;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import com.example.brainy_bee_kids_backend.repositories.ParentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.brainy_bee_kids_backend.dto.ParentLoginRequest;

@Service
public class ParentService {

    private final ParentRepository parentRepository;
    private final KidRepository kidRepository;
    private final PasswordEncoder passwordEncoder;

    public ParentService(
            ParentRepository parentRepository,
            KidRepository kidRepository,
            PasswordEncoder passwordEncoder) {

        this.parentRepository = parentRepository;
        this.kidRepository = kidRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Parent registerParent(ParentRegistration request) {

        // Check whether the email already exists
        if (parentRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        // Check whether passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "Password and confirm password do not match."
            );
        }

        // Create parent
        Parent parent = new Parent();
        parent.setFullName(request.getFullName());
        parent.setEmail(request.getEmail());

        // Hash password before saving
        parent.setPassword(passwordEncoder.encode(request.getPassword()));

        // Save parent
        Parent savedParent = parentRepository.save(parent);

        // Create kid and associate with parent
        Kid kid = new Kid();
        kid.setFullName(request.getKidName());
        kid.setParent(savedParent);

        // Save kid
        kidRepository.save(kid);

        return savedParent;
    }

    public Parent loginParent(ParentLoginRequest request) {

        // Find the parent using their email
        Parent parent = parentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password."
                ));

        // Verify the entered password against the BCrypt password
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                parent.getPassword()
        );

        if (!passwordMatches) {
            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        return parent;
    }

}

