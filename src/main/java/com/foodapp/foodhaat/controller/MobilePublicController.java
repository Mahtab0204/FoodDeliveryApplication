package com.foodapp.foodhaat.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.model.Events;
import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.Review;
import com.foodapp.foodhaat.repository.EventRepository;
import com.foodapp.foodhaat.repository.FoodRepository;
import com.foodapp.foodhaat.repository.ReviewRepository;
import com.foodapp.foodhaat.service.RestaurantService;
import com.foodapp.foodhaat.service.WeatherRecommendationService;

@RestController
@RequestMapping("/api/mobile")
public class MobilePublicController {

    private final RestaurantService restaurantService;
    private final FoodRepository foodRepository;
    private final ReviewRepository reviewRepository;
    private final EventRepository eventRepository;
    private final WeatherRecommendationService weatherRecommendationService;

    public MobilePublicController(
            RestaurantService restaurantService,
            FoodRepository foodRepository,
            ReviewRepository reviewRepository,
            EventRepository eventRepository,
            WeatherRecommendationService weatherRecommendationService
    ) {
        this.restaurantService = restaurantService;
        this.foodRepository = foodRepository;
        this.reviewRepository = reviewRepository;
        this.eventRepository = eventRepository;
        this.weatherRecommendationService = weatherRecommendationService;
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> restaurants() {
        return ResponseEntity.ok(restaurantService.getApprovedRestaurants());
    }

    @GetMapping("/restaurants/search")
    public ResponseEntity<List<Restaurant>> searchRestaurants(@RequestParam String keyword) {
        return ResponseEntity.ok(restaurantService.searchRestaurant(keyword));
    }

    @GetMapping("/restaurants/{id}")
    public ResponseEntity<Map<String, Object>> restaurantDetails(@PathVariable Long id) throws RestaurantException {
        Restaurant restaurant = restaurantService.findRestaurantById(id);
        List<Food> foods = foodRepository.findByRestaurantId(id);
        List<Review> reviews = reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(id);
        Map<String, Object> response = new HashMap<>();
        response.put("restaurant", restaurant);
        response.put("foods", foods);
        response.put("reviews", reviews);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/foods/search")
    public ResponseEntity<List<Food>> searchFoods(@RequestParam String keyword) {
        return ResponseEntity.ok(foodRepository.searchByNameOrCategory(keyword));
    }

    @GetMapping("/foods/latest")
    public ResponseEntity<List<Food>> latestFoods() {
        return ResponseEntity.ok(foodRepository.findTop6ByOrderByIdDesc());
    }

    @GetMapping("/restaurants/{id}/foods")
    public ResponseEntity<List<Food>> restaurantFoods(@PathVariable Long id) {
        return ResponseEntity.ok(foodRepository.findByRestaurantId(id));
    }

    @GetMapping("/events")
    public ResponseEntity<List<Events>> events() {
        return ResponseEntity.ok(eventRepository.findAll());
    }

    @GetMapping("/weather/recommendations")
    public ResponseEntity<List<Food>> weatherRecommendations(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(required = false) Integer hour
    ) throws Exception {
        int currentHour = hour != null ? hour : java.time.LocalTime.now().getHour();
        return ResponseEntity.ok(weatherRecommendationService.getWeatherBasedRecommendations(lat, lon, currentHour));
    }
}
