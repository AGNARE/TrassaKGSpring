package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.domain.Trip;
import org.agn.trassakg.domain.TripStatus;
import org.agn.trassakg.domain.User;
import org.agn.trassakg.dto.TripRequest;
import org.agn.trassakg.dto.TripResponse;
import org.agn.trassakg.repository.TripRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;

    public TripResponse createTrip(TripRequest request) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        log.info("Creating new trip for driver: {}", currentUser.getEmail());

        Trip trip = Trip.builder()
                .driver(currentUser)
                .fromLocation(request.getFromLocation())
                .toLocation(request.getToLocation())
                .departureTime(request.getDepartureTime())
                .price(request.getPrice())
                .availableSeats(request.getAvailableSeats())
                .description(request.getDescription())
                .status(TripStatus.ACTIVE)
                .build();

        Trip savedTrip = tripRepository.save(trip);
        log.debug("Trip saved with ID: {}", savedTrip.getId());

        return mapToResponse(savedTrip);
    }

    public List<TripResponse> searchTrips(String from, String to, LocalDateTime startTime) {
        log.info("Searching trips from {} to {} starting after {}", from, to, startTime);
        return tripRepository.searchTrips(from, to, startTime, TripStatus.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TripResponse getTripById(Long id) {
        log.debug("Fetching trip details for ID: {}", id);
        return tripRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> {
                    log.error("Trip not found with ID: {}", id);
                    return new RuntimeException("Trip not found");
                });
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
