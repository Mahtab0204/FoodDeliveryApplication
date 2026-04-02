package com.foodapp.foodhaat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.model.Review;
import com.foodapp.foodhaat.request.CreateReviewRequest;
import com.foodapp.foodhaat.service.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public ResponseEntity<Review> createReview(
            @RequestBody CreateReviewRequest req,
            @RequestHeader("Authorization") String jwt) throws Exception {

        Review review = reviewService.createReview(req, jwt);
        return ResponseEntity.ok(review);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<Review>> getRestaurantReviews(
            @PathVariable Long restaurantId) throws Exception {

        return ResponseEntity.ok(reviewService.getRestaurantReviews(restaurantId));
    }

    @GetMapping("/food/{foodId}")
    public ResponseEntity<List<Review>> getFoodReviews(
            @PathVariable Long foodId) throws Exception {

        return ResponseEntity.ok(reviewService.getFoodReviews(foodId));
    }
}