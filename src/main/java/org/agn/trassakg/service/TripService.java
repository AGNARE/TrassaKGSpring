package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.domain.Trip;
import org.agn.trassakg.domain.TripStatus;
import org.agn.trassakg.domain.User;
import org.agn.trassakg.dto.TripRequest;
import org.agn.trassakg.dto.TripResponse;
import org.agn.trassakg.repository.UserRepository;
import org.agn.trassakg.repository.TripRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
@Slf4j
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    @Transactional
    public TripResponse createTrip(TripRequest request, String driverUsername) {
        User driver = findUserByUsername(driverUsername);
        log.info("Creating new trip for driver: {}", driver.getEmail());

        Trip trip = Trip.builder()
                .driver(driver)
                .fromLocation(request.getFromLocation())
                .toLocation(request.getToLocation())
                .departureTime(request.getDepartureTime())
                .price(request.getPrice())
                .availableSeats(request.getAvailableSeats())
                .description(request.getDescription())
                .status(TripStatus.SCHEDULED) // Correct status
                .build();

        Trip savedTrip = tripRepository.save(trip);
        log.debug("Trip saved with ID: {}", savedTrip.getId());

        return mapToResponse(savedTrip);
    }

    @Transactional(readOnly = true)
    public Page<TripResponse> searchTrips(String from, String to, LocalDateTime startTime, Pageable pageable) {
        log.info("Searching trips from {} to {} starting after {}", from, to, startTime);
        return tripRepository.searchTrips(from, to, startTime, TripStatus.SCHEDULED, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(Long id) {
        log.debug("Fetching trip details for ID: {}", id);
        return tripRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Trip not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Page<TripResponse> getDriverHistory(String driverUsername, Pageable pageable) {
        User driver = findUserByUsername(driverUsername);
        return tripRepository.findByDriverIdAndStatusIn(
                driver.getId(),
                Arrays.asList(TripStatus.COMPLETED, TripStatus.CANCELED),
                pageable
        ).map(this::mapToResponse);
    }
    
    private User findUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private TripResponse mapToResponse(Trip trip) {
        return TripResponse.builder()
                .id(trip.getId())
                .driverName(trip.getDriver().getFirstName() + " " + trip.getDriver().getLastName())
                .fromLocation(trip.getFromLocation())
                .toLocation(trip.getToLocation())
                .departureTime(trip.getDepartureTime())
                .price(trip.getPrice())
                .availableSeats(trip.getAvailableSeats())
                .description(trip.getDescription())
                .status(trip.getStatus())
                .build();
    }
}
