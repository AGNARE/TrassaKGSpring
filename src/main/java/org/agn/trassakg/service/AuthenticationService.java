package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.domain.User;
import org.agn.trassakg.domain.UserProfile;
import org.agn.trassakg.dto.AuthenticationRequest;
import org.agn.trassakg.dto.AuthenticationResponse;
import org.agn.trassakg.dto.RefreshTokenRequest;
import org.agn.trassakg.dto.RegisterRequest;
import org.agn.trassakg.exception.TokenRefreshException;
import org.agn.trassakg.repository.UserRepository;
import org.agn.trassakg.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${app.jwtRefreshExpirationMs}")
    private Long refreshTokenDurationMs;

    @Transactional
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
        
        // Create and associate the profile, it will be saved by cascade
        UserProfile userProfile = UserProfile.builder()
                .driverRating(0.0)
                .passengerRating(0.0)
                .build();
        user.setUserProfile(userProfile);

        userRepository.save(user);
        log.debug("User and profile saved successfully: {}", user.getEmail());

        String accessToken = jwtService.generateToken(user);
        String refreshToken = createAndSaveRefreshToken(user);

        return new AuthenticationResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        log.info("Authenticating user: {}", request.getEmail());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.error("User not found after authentication: {}", request.getEmail());
                    return new RuntimeException("User not found");
                });

        String accessToken = jwtService.generateToken(user);
        String refreshToken = createAndSaveRefreshToken(user);
        log.debug("Authentication successful for user: {}", request.getEmail());
        return new AuthenticationResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthenticationResponse refreshToken(RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();
        log.debug("Refreshing token");

        return userRepository.findByRefreshToken(requestRefreshToken)
                .map(this::verifyRefreshTokenExpiration)
                .map(user -> {
                    String accessToken = jwtService.generateToken(user);
                    log.info("Token refreshed successfully for user: {}", user.getEmail());
                    return new AuthenticationResponse(accessToken, requestRefreshToken);
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken, "Refresh token not found in database!"));
    }
    
    private String createAndSaveRefreshToken(User user) {
        String refreshToken = jwtService.generateRefreshToken(user);
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        userRepository.save(user);
        return refreshToken;
    }

    private User verifyRefreshTokenExpiration(User user) {
        if (user.getRefreshTokenExpiryDate().isBefore(Instant.now())) {
            userRepository.save(user);
            throw new TokenRefreshException(user.getRefreshToken(), "Refresh token was expired. Please make a new sign-in request");
        }
        return user;
    }
}
