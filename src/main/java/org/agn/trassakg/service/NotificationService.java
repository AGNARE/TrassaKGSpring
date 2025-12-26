package org.agn.trassakg.service;

import com.google.firebase.messaging.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.domain.DeviceToken;
import org.agn.trassakg.domain.User;
import org.agn.trassakg.dto.DeviceTokenDto;
import org.agn.trassakg.repository.DeviceTokenRepository;
import org.agn.trassakg.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final DeviceTokenRepository deviceTokenRepository;
    private final UserRepository userRepository;

    @Transactional
    public DeviceTokenDto registerDeviceToken(String username, String fcmToken) {
        User user = findUserByUsername(username);
        Optional<DeviceToken> existingToken = deviceTokenRepository.findByToken(fcmToken);

        DeviceToken deviceToken;
        if (existingToken.isPresent()) {
            deviceToken = existingToken.get();
            if (!deviceToken.getUser().getId().equals(user.getId())) {
                // If token exists but belongs to another user, reassign it
                deviceToken.setUser(user);
                log.info("FCM token {} reassigned to user {}", fcmToken, username);
            } else {
                log.debug("FCM token {} already registered for user {}", fcmToken, username);
            }
        } else {
            deviceToken = DeviceToken.builder()
                    .user(user)
                    .token(fcmToken)
                    .build();
            log.info("New FCM token {} registered for user {}", fcmToken, username);
        }
        return toDto(deviceTokenRepository.save(deviceToken));
    }

    public void sendNotification(Long userId, String title, String body) {
        List<String> tokens = deviceTokenRepository.findByUserId(userId).stream()
                .map(DeviceToken::getToken)
                .collect(Collectors.toList());

        if (tokens.isEmpty()) {
            log.info("No FCM tokens found for user ID: {}", userId);
            return;
        }

        Notification notification = Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build();

        MulticastMessage message = MulticastMessage.builder()
                .setNotification(notification)
                .addAllTokens(tokens)
                .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            log.info("Sent message to {} devices. Success: {}, Failed: {}", tokens.size(), response.getSuccessCount(), response.getFailureCount());
            if (response.getFailureCount() > 0) {
                response.getResponses().forEach(sendResponse -> {
                    if (!sendResponse.isSuccessful()) {
                        log.warn("Failed to send message to token {}: {}", sendResponse.getMessageId(), sendResponse.getException().getMessage());
                        // Consider removing invalid tokens from DB
                    }
                });
            }
        } catch (FirebaseMessagingException e) {
            log.error("Error sending FCM message to user {}: {}", userId, e.getMessage());
        }
    }

    private User findUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private DeviceTokenDto toDto(DeviceToken deviceToken) {
        return DeviceTokenDto.builder()
                .id(deviceToken.getId())
                .userId(deviceToken.getUser().getId())
                .token(deviceToken.getToken())
                .createdAt(deviceToken.getCreatedAt())
                .updatedAt(deviceToken.getUpdatedAt())
                .build();
    }
}
