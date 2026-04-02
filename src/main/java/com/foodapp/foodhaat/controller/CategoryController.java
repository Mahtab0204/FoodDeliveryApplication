package com.foodapp.foodhaat.controller;

import java.util.List;

import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.service.RestaurantService;
import com.foodapp.foodhaat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.model.Category;
import com.foodapp.foodhaat.service.CategoryService;

@RestController
@RequestMapping("/api")
public class CategoryController {

    @Autowired
    public CategoryService categoryService;

    @Autowired
    public UserService userService;

    @Autowired
    public RestaurantService restaurantService;

    @PostMapping("/admin/category")
    public ResponseEntity<Category> createdCategory(
            @RequestHeader("Authorization") String jwt,
            @RequestBody Category category) throws RestaurantException, UserException {

        User user = userService.findUserProfileByJwt(jwt);

        // owner must have approved restaurant
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        Category createdCategory = categoryService.createCategory(category.getName(), user.getId());
        return new ResponseEntity<>(createdCategory, HttpStatus.OK);
    }


    @PostMapping("/category/admin/create-categories")
    public ResponseEntity<Category> createdCategoryLegacy(
            @RequestHeader("Authorization") String jwt,
            @RequestBody Category category) throws RestaurantException, UserException {
        return createdCategory(jwt, category);
    }

    @GetMapping("/category/get-categories-restaurants")
    public ResponseEntity<List<Category>> getRestaurantsCategoryLegacy(
            @RequestParam("restaurantId") Long restaurantId) throws RestaurantException {
        List<Category> categories = categoryService.findCategoryByRestaurantId(restaurantId);
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    @GetMapping("/category/restaurant/{id}")
    public ResponseEntity<List<Category>> getRestaurantsCategory(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt) throws RestaurantException, UserException {

        User user = userService.findUserProfileByJwt(jwt);

        // owner must have approved restaurant
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        if (!restaurant.getId().equals(id)) {
            throw new RestaurantException("You are not allowed to view this restaurant categories");
        }

        List<Category> categories = categoryService.findCategoryByRestaurantId(id);
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }
}