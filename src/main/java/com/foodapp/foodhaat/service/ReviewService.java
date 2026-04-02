package com.foodapp.foodhaat.service;

import java.util.List;

import com.foodapp.foodhaat.model.Review;
import com.foodapp.foodhaat.request.CreateReviewRequest;

public interface ReviewService {

    Review createReview(CreateReviewRequest req, String jwt) throws Exception;

    List<Review> getRestaurantReviews(Long restaurantId) throws Exception;

    List<Review> getFoodReviews(Long foodId) throws Exception;
}