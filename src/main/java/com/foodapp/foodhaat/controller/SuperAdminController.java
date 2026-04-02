package com.foodapp.foodhaat.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.RestaurantRepository;
import com.foodapp.foodhaat.service.RestaurantService;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/super-admin")
public class SuperAdminController {

    private final UserService userService;
    private final RestaurantService restaurantService;
    private final RestaurantRepository restaurantRepository;

    public SuperAdminController(
            UserService userService,
            RestaurantService restaurantService,
            RestaurantRepository restaurantRepository
    ) {
        this.userService = userService;
        this.restaurantService = restaurantService;
        this.restaurantRepository = restaurantRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @GetMapping("/customers")
    public ResponseEntity<List<User>> getAllCustomers() {
        return ResponseEntity.ok(userService.getAllCustomers());
    }

    @GetMapping("/restaurant-owners")
    public ResponseEntity<List<User>> getAllRestaurantOwners() {
        return ResponseEntity.ok(userService.getAllRestaurantOwners());
    }

    @GetMapping("/pending-owners")
    public ResponseEntity<List<User>> getPendingRestaurantOwners() {
        return ResponseEntity.ok(userService.getPendingRestaurantOwners());
    }

    @GetMapping("/pending-restaurants")
    public ResponseEntity<List<Restaurant>> getPendingRestaurants() {
        return ResponseEntity.ok(restaurantRepository.findByStatus("PENDING"));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalCustomers", userService.getAllCustomers().size());
        stats.put("totalRestaurantOwners", userService.getAllRestaurantOwners().size());
        stats.put("totalRestaurants", restaurantRepository.count());
        stats.put("pendingRestaurants", restaurantRepository.findByStatus("PENDING").size());
        stats.put("approvedRestaurants", restaurantRepository.findByStatus("APPROVED").size());
        stats.put("rejectedRestaurants", restaurantRepository.findByStatus("REJECTED").size());

        return ResponseEntity.ok(stats);
    }

    @PutMapping("/restaurants/{id}/approve")
    public ResponseEntity<Restaurant> approveRestaurant(@PathVariable Long id) throws RestaurantException {
        Restaurant restaurant = restaurantService.findRestaurantById(id);
        restaurant.setStatus("APPROVED");
        restaurant.setOpen(true);
        return ResponseEntity.ok(restaurantRepository.save(restaurant));
    }

    @PutMapping("/restaurants/{id}/reject")
    public ResponseEntity<Restaurant> rejectRestaurant(@PathVariable Long id) throws RestaurantException {
        Restaurant restaurant = restaurantService.findRestaurantById(id);
        restaurant.setStatus("REJECTED");
        restaurant.setOpen(false);
        return ResponseEntity.ok(restaurantRepository.save(restaurant));
    }
}