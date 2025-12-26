package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import org.agn.trassakg.domain.*;
import org.agn.trassakg.dto.CreateReviewRequest;
import org.agn.trassakg.dto.ReviewDto;
import org.agn.trassakg.exception.ReviewException;
import org.agn.trassakg.repository.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final UserProfileRepository userProfileRepository;

    @Transactional
    public ReviewDto createReview(String authorUsername, CreateReviewRequest request) {
        User author = findUserByUsername(authorUsername);
        User targetUser = findUserById(request.getTargetUserId());
        Trip trip = findTripById(request.getTripId());

        // 1. Verify trip is completed
        if (trip.getStatus() != TripStatus.COMPLETED) {
            throw new ReviewException("Cannot review for a trip that is not completed.");
        }

        // 2. Verify author was part of the trip (driver or confirmed passenger)
        boolean isAuthorDriver = trip.getDriver().getId().equals(author.getId());
        boolean isAuthorPassenger = bookingRepository.findByTripId(trip.getId()).stream()
                .anyMatch(booking -> booking.getPassenger().getId().equals(author.getId()) && booking.getStatus() == BookingStatus.CONFIRMED);

        if (!isAuthorDriver && !isAuthorPassenger) {
            throw new ReviewException("Review author was not part of this trip.");
        }
        
        // 3. Verify target user was part of the trip
        boolean isTargetUserDriver = trip.getDriver().getId().equals(targetUser.getId());
        boolean isTargetUserPassenger = bookingRepository.findByTripId(trip.getId()).stream()
                .anyMatch(booking -> booking.getPassenger().getId().equals(targetUser.getId()) && booking.getStatus() == BookingStatus.CONFIRMED);

        if (!isTargetUserDriver && !isTargetUserPassenger) {
            throw new ReviewException("Target user was not part of this trip.");
        }

        // 4. Prevent self-review
        if (author.getId().equals(targetUser.getId())) {
            throw new ReviewException("Cannot review yourself.");
        }
        
        // 5. Check if already reviewed
        reviewRepository.findByTripIdAndAuthorIdAndTargetUserId(trip.getId(), author.getId(), targetUser.getId())
                .ifPresent(r -> { throw new ReviewException("You have already reviewed this user for this trip."); });

        Review review = Review.builder()
                .trip(trip)
                .author(author)
                .targetUser(targetUser)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        reviewRepository.save(review);
        updateUserAverageRating(targetUser); // Update target user's average rating

        return toDto(review);
    }

    private User findUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + userId));
    }

    private Trip findTripById(Long tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ReviewException("Trip not found with ID: " + tripId));
    }

    private void updateUserAverageRating(User targetUser) {
        UserProfile userProfile = userProfileRepository.findById(targetUser.getId())
                .orElseThrow(() -> new ReviewException("UserProfile not found for user: " + targetUser.getEmail()));

        // Calculate average driver rating if target is a driver
        if (targetUser.getRole() == Role.DRIVER) {
            reviewRepository.findAverageDriverRatingByUserId(targetUser.getId())
                    .ifPresent(userProfile::setDriverRating);
        }

        // Calculate average passenger rating if target is a passenger
        if (targetUser.getRole() == Role.PASSENGER) {
            reviewRepository.findAveragePassengerRatingByUserId(targetUser.getId())
                    .ifPresent(userProfile::setPassengerRating);
        }
        userProfileRepository.save(userProfile);
    }
    
    private ReviewDto toDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .tripId(review.getTrip().getId())
                .authorId(review.getAuthor().getId())
                .authorName(review.getAuthor().getFirstName() + " " + review.getAuthor().getLastName())
                .targetUserId(review.getTargetUser().getId())
                .targetUserName(review.getTargetUser().getFirstName() + " " + review.getTargetUser().getLastName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
