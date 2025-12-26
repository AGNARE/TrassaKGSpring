package org.agn.trassakg.repository;

import org.agn.trassakg.domain.Trip;
import org.agn.trassakg.domain.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    @Query("SELECT t FROM Trip t WHERE lower(t.fromLocation) LIKE lower(concat('%', :from, '%')) " +
           "AND lower(t.toLocation) LIKE lower(concat('%', :to, '%')) " +
           "AND t.departureTime >= :startTime AND t.status = :status AND t.availableSeats > 0")
    Page<Trip> searchTrips(@Param("from") String from,
                         @Param("to") String to,
                         @Param("startTime") LocalDateTime startTime,
                         @Param("status") TripStatus status,
                         Pageable pageable);

    List<Trip> findByDriverId(Long driverId);

    Page<Trip> findByDriverIdAndStatusIn(Long driverId, List<TripStatus> statuses, Pageable pageable);
}
