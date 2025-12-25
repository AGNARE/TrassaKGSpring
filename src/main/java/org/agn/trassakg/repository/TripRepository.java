package org.agn.trassakg.repository;

import org.agn.trassakg.domain.Trip;
import org.agn.trassakg.domain.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    @Query("SELECT t FROM Trip t WHERE t.fromLocation = :from AND t.toLocation = :to " +
            "AND t.departureTime >= :startTime AND t.status = :status")
    List<Trip> searchTrips(@Param("from") String from,
            @Param("to") String to,
            @Param("startTime") LocalDateTime startTime,
            @Param("status") TripStatus status);

    List<Trip> findByDriverId(Long driverId);
}
