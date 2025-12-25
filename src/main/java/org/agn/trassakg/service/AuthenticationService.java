package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.domain.User;
import org.agn.trassakg.dto.AuthenticationRequest;
import org.agn.trassakg.dto.AuthenticationResponse;
import org.agn.trassakg.dto.RegisterRequest;
import org.agn.trassakg.repository.UserRepository;
import org.agn.trassakg.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());
        var user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .build();
        repository.save(user);
        log.debug("User saved successfully: {}", user.getEmail());
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        log.info("Authenticating user: {}", request.getEmail());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.error("User not found after authentication: {}", request.getEmail());
                    return new RuntimeException("User not found");
                });
        var jwtToken = jwtService.generateToken(user);
        log.debug("Authentication successful for user: {}", request.getEmail());
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthenticationResponse refreshToken(String authHeader) {
        log.debug("Refreshing token");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Invalid refresh token attempt: missing or malformed header");
            throw new IllegalArgumentException("Invalid Bearer token");
        }
        final String jwt = authHeader.substring(7);
        final String userEmail = jwtService.extractUsername(jwt);
        if (userEmail != null) {
            var user = repository.findByEmail(userEmail)
                    .orElseThrow(() -> {
                        log.error("User not found for token refresh: {}", userEmail);
                        return new RuntimeException("User not found");
                    });
            if (jwtService.isTokenValid(jwt, user)) {
                var newToken = jwtService.generateToken(user);
                log.info("Token refreshed successfully for user: {}", userEmail);
                return AuthenticationResponse.builder()
                        .token(newToken)
                        .build();
            }
        }
        log.warn("Token refresh failed for provided token");
        throw new IllegalArgumentException("Invalid token");
    }
}
