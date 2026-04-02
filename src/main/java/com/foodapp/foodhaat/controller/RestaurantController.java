package com.foodapp.foodhaat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.dto.RestaurantDto;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.service.RestaurantService;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping({"/api/restaurants", "/api/restaurants/customers"})
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private UserService userService;

    @GetMapping({"/search", "/search-restaurants"})
    public ResponseEntity<List<Restaurant>> findRestaurantByName(
            @RequestParam String keyword) {
        List<Restaurant> restaurant = restaurantService.searchRestaurant(keyword);
        return ResponseEntity.ok(restaurant);
    }

    @GetMapping({"", "/get-all-restaurants"})
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {

        // only approved restaurants
        List<Restaurant> restaurants = restaurantService.getApprovedRestaurants();

        return ResponseEntity.ok(restaurants);
    }

    @GetMapping({"/{id}", "/get-restaurants/{id}"})
    public ResponseEntity<Restaurant> findRestaurantById(
            @PathVariable Long id) throws RestaurantException {

        Restaurant restaurant = restaurantService.findRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    @PutMapping({"/{id}/add-favorites", "/add-favorites/{id}"})
    public ResponseEntity<RestaurantDto> addToFavorite(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long id) throws RestaurantException, UserException {

        User user = userService.findUserProfileByJwt(jwt);
        RestaurantDto restaurant = restaurantService.addToFavorites(id, user);
        return ResponseEntity.ok(restaurant);
    }
}