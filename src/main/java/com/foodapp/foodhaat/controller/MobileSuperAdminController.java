package com.foodapp.foodhaat.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.RestaurantRepository;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/mobile/super-admin")
public class MobileSuperAdminController {

    private final UserService userService;
    private final RestaurantRepository restaurantRepository;

    public MobileSuperAdminController(UserService userService, RestaurantRepository restaurantRepository) {
        this.userService = userService;
        this.restaurantRepository = restaurantRepository;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        List<User> customers = userService.getAllCustomers();
        List<User> owners = userService.getAllRestaurantOwners();
        List<User> pendingOwners = userService.getPendingRestaurantOwners();
        List<Restaurant> pendingRestaurants = restaurantRepository.findByStatus("PENDING");

        Map<String, Object> response = new HashMap<>();
        response.put("stats", Map.of(
                "totalCustomers", customers.size(),
                "totalRestaurantOwners", owners.size(),
                "pendingRestaurantOwners", pendingOwners.size(),
                "totalRestaurants", restaurantRepository.count(),
                "pendingRestaurants", pendingRestaurants.size(),
                "approvedRestaurants", restaurantRepository.findByStatus("APPROVED").size(),
                "rejectedRestaurants", restaurantRepository.findByStatus("REJECTED").size()
        ));
        response.put("pendingOwners", pendingOwners);
        response.put("pendingRestaurants", pendingRestaurants);
        response.put("allOwners", owners);
        return ResponseEntity.ok(response);
    }
}
