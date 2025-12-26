package org.agn.trassakg.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.agn.trassakg.dto.CreateReviewRequest;
import org.agn.trassakg.dto.ReviewDto;
import org.agn.trassakg.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReviewDto> createReview(
            @RequestBody @Valid CreateReviewRequest request,
            Authentication authentication) {
        ReviewDto review = reviewService.createReview(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }
}
