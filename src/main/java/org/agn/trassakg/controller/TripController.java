package org.agn.trassakg.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.dto.TripRequest;
import org.agn.trassakg.dto.TripResponse;
import org.agn.trassakg.service.TripService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/trips")
@Slf4j
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<TripResponse> createTrip(@RequestBody @Valid TripRequest request, Authentication authentication) {
        log.info("Received request to create trip from {} to {}", request.getFromLocation(), request.getToLocation());
        TripResponse response = tripService.createTrip(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<TripResponse>> searchTrips(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            Pageable pageable) {
        log.info("Received search request: from={}, to={}, startTime={}, pageable={}", from, to, startTime, pageable);
        return ResponseEntity.ok(tripService.searchTrips(from, to, startTime, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable Long id) {
        log.info("Received request to fetch trip details for ID: {}", id);
        return ResponseEntity.ok(tripService.getTripById(id));
    }

    @GetMapping("/driver/history")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<Page<TripResponse>> getDriverHistory(Authentication authentication, Pageable pageable) {
        log.info("Fetching trip history for driver: {}", authentication.getName());
        return ResponseEntity.ok(tripService.getDriverHistory(authentication.getName(), pageable));
    }
}
