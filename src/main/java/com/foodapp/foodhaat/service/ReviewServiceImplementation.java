package com.foodapp.foodhaat.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.Review;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.FoodRepository;
import com.foodapp.foodhaat.repository.RestaurantRepository;
import com.foodapp.foodhaat.repository.ReviewRepository;
import com.foodapp.foodhaat.request.CreateReviewRequest;

@Service
public class ReviewServiceImplementation implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private UserService userService;

    @Override
    public Review createReview(CreateReviewRequest req, String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);

        Optional<Restaurant> restaurantOptional = restaurantRepository.findById(req.getRestaurantId());
        if (restaurantOptional.isEmpty()) {
            throw new Exception("Restaurant not found");
        }

        Optional<Food> foodOptional = foodRepository.findById(req.getFoodId());
        if (foodOptional.isEmpty()) {
            throw new Exception("Food not found");
        }

        Review review = new Review();
        review.setCustomer(user);
        review.setRestaurant(restaurantOptional.get());
        review.setFood(foodOptional.get());
        review.setRating(req.getRating());
        review.setComment(req.getComment());
        review.setCreatedAt(new Date());

        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getRestaurantReviews(Long restaurantId) throws Exception {
        return reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
    }

    @Override
    public List<Review> getFoodReviews(Long foodId) throws Exception {
        return reviewRepository.findByFoodIdOrderByCreatedAtDesc(foodId);
    }
}