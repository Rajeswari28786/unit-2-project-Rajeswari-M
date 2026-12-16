package com.example.brainy_bee_kids_backend.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import com.example.brainy_bee_kids_backend.models.Kid;
import com.example.brainy_bee_kids_backend.repositories.KidRepository;
import org.springframework.security.core.userdetails.User;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;
    private final CustomerUserDetailsService userDetailsService;
    private final KidRepository kidRepository;

    public JwtRequestFilter(
            JWTUtil jwtUtil,
            CustomerUserDetailsService userDetailsService,
            KidRepository kidRepository) {

        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.kidRepository = kidRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")) {

            String jwt = authorizationHeader.substring(7);

            try {
                String subject = jwtUtil.extractEmail(jwt);
                String role = jwtUtil.extractRole(jwt);

                UserDetails userDetails = null;

                if ("PARENT".equals(role)) {

                    userDetails =
                            userDetailsService.loadUserByUsername(subject);

                } else if ("KID".equals(role)) {

                    Long kidId = Long.parseLong(subject);

                    Kid kid = kidRepository.findById(kidId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException("Kid not found."));

                    userDetails = User.withUsername(
                                    String.valueOf(kid.getKidId()))
                            .password("")
                            .roles("KID")
                            .build();
                }

                if (userDetails != null
                        && jwtUtil.validateToken(
                        jwt, userDetails.getUsername())) {

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities());

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }

            } catch (Exception exception) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}