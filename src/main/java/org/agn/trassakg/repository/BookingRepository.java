package org.agn.trassakg.repository;

import org.agn.trassakg.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // For drivers to find a booking in their trip
    @Query("SELECT b FROM Booking b WHERE b.id = :bookingId AND b.trip.driver.id = :driverId")
    Optional<Booking> findByIdAndDriverId(@Param("bookingId") Long bookingId, @Param("driverId") Long driverId);

    // For passengers to see their bookings
    List<Booking> findByPassengerId(Long passengerId);
    
    // For drivers to see all bookings for their trip
    List<Booking> findByTripId(Long tripId);
}
