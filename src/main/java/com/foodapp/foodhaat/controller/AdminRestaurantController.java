package com.foodapp.foodhaat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.request.CreateRestaurantRequest;
import com.foodapp.foodhaat.response.ApiResponse;
import com.foodapp.foodhaat.service.RestaurantService;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/admin/restaurants")
public class AdminRestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private UserService userService;


    @PostMapping("/create-restaurants")
    public ResponseEntity<Restaurant> createRestaurantLegacy(
            @RequestBody CreateRestaurantRequest req,
            @RequestHeader("Authorization") String jwt) throws UserException {
        return createRestaurant(req, jwt);
    }

    @PutMapping("/update-restaurants/{id}")
    public ResponseEntity<Restaurant> updateRestaurantLegacy(
            @PathVariable Long id,
            @RequestBody CreateRestaurantRequest req,
            @RequestHeader("Authorization") String jwt) throws RestaurantException, UserException {
        return updateRestaurant(id, req, jwt);
    }

    @DeleteMapping("/delete-restaurants/{id}")
    public ResponseEntity<ApiResponse> deleteRestaurantByIdLegacy(
            @PathVariable("id") Long restaurantId,
            @RequestHeader("Authorization") String jwt) throws RestaurantException, UserException {
        return deleteRestaurantById(restaurantId, jwt);
    }

    @PutMapping("/update-restaurants-status/{id}")
    public ResponseEntity<Restaurant> updateRestaurantStatusLegacy(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long id) throws RestaurantException, UserException {
        return updateRestaurantStatus(jwt, id);
    }

    @GetMapping("/get-restaurants-user")
    public ResponseEntity<Restaurant> findRestaurantByUserIdLegacy(
            @RequestHeader("Authorization") String jwt) throws RestaurantException, UserException {
        return findRestaurantByUserId(jwt);
    }

    @PostMapping()
    public ResponseEntity<Restaurant> createRestaurant(
            @RequestBody CreateRestaurantRequest req,
            @RequestHeader("Authorization") String jwt) throws UserException {

        User user = userService.findUserProfileByJwt(jwt);

        Restaurant restaurant = restaurantService.createRestaurant(req, user);
        return ResponseEntity.ok(restaurant);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> updateRestaurant(
            @PathVariable Long id,
            @RequestBody CreateRestaurantRequest req,
            @RequestHeader("Authorization") String jwt) throws RestaurantException, UserException {

        User user = userService.findUserProfileByJwt(jwt);

        // owner must have approved restaurant first
        restaurantService.getApprovedRestaurantByUserId(user.getId());

        Restaurant restaurant = restaurantService.updateRestaurant(id, req);
        return ResponseEntity.ok(restaurant);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteRestaurantById(
            @PathVariable("id") Long restaurantId,
            @RequestHeader("Authorization") String jwt) throws RestaurantException, UserException {

        User user = userService.findUserProfileByJwt(jwt);

        // owner must have approved restaurant first
        restaurantService.getApprovedRestaurantByUserId(user.getId());

        restaurantService.deleteRestaurant(restaurantId);

        ApiResponse res = new ApiResponse("Restaurant Deleted with id Successfully", true);
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Restaurant> updateRestaurantStatus(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long id) throws RestaurantException, UserException {

        User user = userService.findUserProfileByJwt(jwt);

        // owner must have approved restaurant first
        restaurantService.getApprovedRestaurantByUserId(user.getId());

        Restaurant restaurant = restaurantService.updateRestaurantStatus(id);
        return ResponseEntity.ok(restaurant);
    }

    @GetMapping("/user")
    public ResponseEntity<Restaurant> findRestaurantByUserId(
            @RequestHeader("Authorization") String jwt) throws RestaurantException, UserException {

        User user = userService.findUserProfileByJwt(jwt);

        // if not approved, this will throw exception
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        return ResponseEntity.ok(restaurant);
    }
}