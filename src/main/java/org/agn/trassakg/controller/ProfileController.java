package org.agn.trassakg.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.agn.trassakg.dto.CreateVehicleRequest;
import org.agn.trassakg.dto.UpdateUserProfileRequest;
import org.agn.trassakg.dto.UserProfileDto;
import org.agn.trassakg.dto.VehicleDto;
import org.agn.trassakg.service.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(profileService.getUserProfile(authentication.getName()));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> updateMyProfile(@RequestBody @Valid UpdateUserProfileRequest request, Authentication authentication) {
        return ResponseEntity.ok(profileService.updateUserProfile(authentication.getName(), request));
    }

    @PostMapping("/me/vehicles")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<VehicleDto> addMyVehicle(@RequestBody @Valid CreateVehicleRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.addVehicle(authentication.getName(), request));
    }

    @GetMapping("/me/vehicles")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<VehicleDto>> getMyVehicles(Authentication authentication) {
        return ResponseEntity.ok(profileService.getVehicles(authentication.getName()));
    }

    @DeleteMapping("/me/vehicles/{id}")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<Void> deleteMyVehicle(@PathVariable Long id, Authentication authentication) {
        profileService.deleteVehicle(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
