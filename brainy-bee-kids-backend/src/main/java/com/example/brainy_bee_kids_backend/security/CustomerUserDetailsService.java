package com.example.brainy_bee_kids_backend.security;
import com.example.brainy_bee_kids_backend.models.Parent;
import com.example.brainy_bee_kids_backend.repositories.ParentRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomerUserDetailsService implements UserDetailsService {

    private final ParentRepository parentRepository;

    public CustomerUserDetailsService(ParentRepository parentRepository) {
        this.parentRepository = parentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Parent parent = parentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Parent not found with email: " + email
                        )
                );

        return User.builder()
                .username(parent.getEmail())
                .password(parent.getPassword())
                .roles("PARENT")
                .build();
    }
}
