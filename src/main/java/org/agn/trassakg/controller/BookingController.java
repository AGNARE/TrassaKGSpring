package org.agn.trassakg.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.agn.trassakg.dto.BookingDto;
import org.agn.trassakg.dto.CreateBookingRequest;
import org.agn.trassakg.dto.UpdateBookingStatusRequest;
import org.agn.trassakg.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/trips/{tripId}/bookings")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<BookingDto> createBooking(
            @PathVariable Long tripId,
            @RequestBody @Valid CreateBookingRequest request,
            Authentication authentication) {
        BookingDto booking = bookingService.createBooking(authentication.getName(), tripId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }

    @GetMapping("/trips/{tripId}/bookings")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<BookingDto>> getBookingsForTrip(
            @PathVariable Long tripId,
            Authentication authentication) {
        return ResponseEntity.ok(bookingService.getBookingsForTrip(authentication.getName(), tripId));
    }

    @PatchMapping("/bookings/{bookingId}/status")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<BookingDto> updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestBody @Valid UpdateBookingStatusRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(bookingService.updateBookingStatus(authentication.getName(), bookingId, request));
    }

    @GetMapping("/bookings/my-bookings")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<List<BookingDto>> getMyBookings(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getMyBookings(authentication.getName()));
    }
}
