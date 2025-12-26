package org.agn.trassakg.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.agn.trassakg.dto.DeviceTokenDto;
import org.agn.trassakg.dto.DeviceTokenRequest;
import org.agn.trassakg.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/token")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DeviceTokenDto> registerDeviceToken(
            @RequestBody @Valid DeviceTokenRequest request,
            Authentication authentication) {
        DeviceTokenDto deviceToken = notificationService.registerDeviceToken(authentication.getName(), request.getToken());
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceToken);
    }

    // Optional: for testing or admin panel to send notifications
    @PostMapping("/test/{userId}")
    @PreAuthorize("hasRole('ADMIN')") // Only admins can send test notifications
    public ResponseEntity<Void> sendTestNotification(
            @PathVariable Long userId,
            @RequestParam String title,
            @RequestParam String body) {
        notificationService.sendNotification(userId, title, body);
        return ResponseEntity.ok().build();
    }
}
