package org.agn.trassakg.repository;

import org.agn.trassakg.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    // Check if an author has already reviewed a target user for a specific trip
    Optional<Review> findByTripIdAndAuthorIdAndTargetUserId(Long tripId, Long authorId, Long targetUserId);

    // Calculate average rating for a target user (as driver)
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.targetUser.id = :userId AND r.targetUser.role = 'DRIVER'")
    Optional<Double> findAverageDriverRatingByUserId(@Param("userId") Long userId);

    // Calculate average rating for a target user (as passenger)
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.targetUser.id = :userId AND r.targetUser.role = 'PASSENGER'")
    Optional<Double> findAveragePassengerRatingByUserId(@Param("userId") Long userId);
}
