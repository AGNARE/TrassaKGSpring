package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import org.agn.trassakg.domain.User;
import org.agn.trassakg.domain.Vehicle;
import org.agn.trassakg.dto.CreateVehicleRequest;
import org.agn.trassakg.dto.UpdateUserProfileRequest;
import org.agn.trassakg.dto.UserProfileDto;
import org.agn.trassakg.dto.VehicleDto;
import org.agn.trassakg.repository.UserRepository;
import org.agn.trassakg.repository.VehicleRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    @Transactional(readOnly = true)
    public UserProfileDto getUserProfile(String username) {
        User user = findUserByUsernameWithDetails(username);
        return userToUserProfileDto(user);
    }

    @Transactional
    public UserProfileDto updateUserProfile(String username, UpdateUserProfileRequest request) {
        User user = findUserByUsernameWithDetails(username);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(request.getRole());
        user.getUserProfile().setBio(request.getBio());

        // No need to save profile separately due to cascade
        userRepository.save(user);
        return userToUserProfileDto(user);
    }

    @Transactional
    public VehicleDto addVehicle(String username, CreateVehicleRequest request) {
        User owner = findUserByUsernameWithDetails(username);
        Vehicle vehicle = Vehicle.builder()
                .owner(owner)
                .make(request.getMake())
                .model(request.getModel())
                .year(request.getYear())
                .color(request.getColor())
                .licensePlate(request.getLicensePlate())
                .build();
        
        // The vehicle is saved by cascade when we save the user, but returning the DTO requires an ID.
        // So we save vehicle explicitly here. The relationship is managed by JPA.
        vehicleRepository.save(vehicle);
        return vehicleToVehicleDto(vehicle);
    }

    @Transactional(readOnly = true)
    public List<VehicleDto> getVehicles(String username) {
        User user = findUserByUsernameWithDetails(username);
        return user.getVehicles().stream()
                .map(this::vehicleToVehicleDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteVehicle(String username, Long vehicleId) {
        User user = findUserByUsernameWithDetails(username);
        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId, user.getId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found or you don't have permission to delete it"));
        
        // The bidirectional relationship will handle removal from the user's list
        vehicleRepository.delete(vehicle);
    }
    
    private User findUserByUsernameWithDetails(String username) {
        return userRepository.findByEmailWithProfileAndVehicles(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private UserProfileDto userToUserProfileDto(User user) {
        List<VehicleDto> vehicleDtos = user.getVehicles().stream()
                .map(this::vehicleToVehicleDto)
                .collect(Collectors.toList());

        return UserProfileDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .currentRole(user.getRole())
                .bio(user.getUserProfile().getBio())
                .driverRating(user.getUserProfile().getDriverRating())
                .passengerRating(user.getUserProfile().getPassengerRating())
                .vehicles(vehicleDtos)
                .build();
    }

    private VehicleDto vehicleToVehicleDto(Vehicle vehicle) {
        return VehicleDto.builder()
                .id(vehicle.getId())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .color(vehicle.getColor())
                .licensePlate(vehicle.getLicensePlate())
                .build();
    }
}
