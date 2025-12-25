package org.agn.trassakg.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.dto.TripRequest;
import org.agn.trassakg.dto.TripResponse;
import org.agn.trassakg.service.TripService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
@Slf4j
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(@RequestBody TripRequest request) {
        log.info("Received request to create trip from {} to {}", request.getFromLocation(), request.getToLocation());
        return ResponseEntity.ok(tripService.createTrip(request));
    }

    @GetMapping
    public ResponseEntity<List<TripResponse>> searchTrips(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime) {
        log.info("Received search request: from={}, to={}, startTime={}", from, to, startTime);
        return ResponseEntity.ok(tripService.searchTrips(from, to, startTime));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable Long id) {
        log.info("Received request to fetch trip details for ID: {}", id);
        return ResponseEntity.ok(tripService.getTripById(id));
    }
}
