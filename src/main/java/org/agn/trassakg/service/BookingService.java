package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import org.agn.trassakg.domain.*;
import org.agn.trassakg.dto.BookingDto;
import org.agn.trassakg.dto.CreateBookingRequest;
import org.agn.trassakg.dto.UpdateBookingStatusRequest;
import org.agn.trassakg.exception.BookingException;
import org.agn.trassakg.repository.BookingRepository;
import org.agn.trassakg.repository.TripRepository;
import org.agn.trassakg.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;

    @Transactional
    public BookingDto createBooking(String passengerUsername, Long tripId, CreateBookingRequest request) {
        User passenger = findUserByUsername(passengerUsername);
        Trip trip = findTripById(tripId);

        if (trip.getStatus() != TripStatus.SCHEDULED) {
            throw new BookingException("Trip is not scheduled and cannot be booked.");
        }
        if (trip.getDriver().getId().equals(passenger.getId())) {
            throw new BookingException("Driver cannot book their own trip.");
        }
        if (trip.getAvailableSeats() < request.getSeatsBooked()) {
            throw new BookingException("Not enough available seats.");
        }

        trip.setAvailableSeats(trip.getAvailableSeats() - request.getSeatsBooked());
        tripRepository.save(trip);

        Booking booking = Booking.builder()
                .passenger(passenger)
                .trip(trip)
                .seatsBooked(request.getSeatsBooked())
                .status(BookingStatus.PENDING) // Always pending until driver confirms
                .build();
        
        bookingRepository.save(booking);
        return toDto(booking);
    }

    @Transactional
    public BookingDto updateBookingStatus(String driverUsername, Long bookingId, UpdateBookingStatusRequest request) {
        User driver = findUserByUsername(driverUsername);
        Booking booking = bookingRepository.findByIdAndDriverId(bookingId, driver.getId())
                .orElseThrow(() -> new BookingException("Booking not found or you are not the driver for this trip."));

        // If a confirmed booking is rejected/canceled, return the seats
        if (booking.getStatus() == BookingStatus.CONFIRMED &&
            (request.getStatus() == BookingStatus.REJECTED || request.getStatus() == BookingStatus.CANCELED)) {
            Trip trip = booking.getTrip();
            trip.setAvailableSeats(trip.getAvailableSeats() + booking.getSeatsBooked());
            tripRepository.save(trip);
        }

        booking.setStatus(request.getStatus());
        bookingRepository.save(booking);
        return toDto(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getBookingsForTrip(String driverUsername, Long tripId) {
        User driver = findUserByUsername(driverUsername);
        Trip trip = findTripById(tripId);
        if (!trip.getDriver().getId().equals(driver.getId())) {
            throw new BookingException("You are not the driver of this trip.");
        }
        return bookingRepository.findByTripId(tripId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getMyBookings(String passengerUsername) {
        User passenger = findUserByUsername(passengerUsername);
        return bookingRepository.findByPassengerId(passenger.getId()).stream().map(this::toDto).collect(Collectors.toList());
    }

    private User findUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private Trip findTripById(Long tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new BookingException("Trip not found with ID: " + tripId));
    }
    
    private BookingDto toDto(Booking booking) {
        return BookingDto.builder()
                .id(booking.getId())
                .tripId(booking.getTrip().getId())
                .passengerId(booking.getPassenger().getId())
                .passengerName(booking.getPassenger().getFirstName() + " " + booking.getPassenger().getLastName())
                .seatsBooked(booking.getSeatsBooked())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
