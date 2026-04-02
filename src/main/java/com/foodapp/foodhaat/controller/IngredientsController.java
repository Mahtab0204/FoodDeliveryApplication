package com.foodapp.foodhaat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.IngredientCategory;
import com.foodapp.foodhaat.model.IngredientsItem;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.request.CreateIngredientCategoryRequest;
import com.foodapp.foodhaat.request.CreateIngredientRequest;
import com.foodapp.foodhaat.service.IngredientsService;
import com.foodapp.foodhaat.service.RestaurantService;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/admin/ingredients")
public class IngredientsController {

    @Autowired
    private IngredientsService ingredientService;

    @Autowired
    private UserService userService;

    @Autowired
    private RestaurantService restaurantService;


    @PostMapping("/create-categories")
    public ResponseEntity<IngredientCategory> createIngredientsCategoryLegacy(
            @RequestBody CreateIngredientCategoryRequest req,
            @RequestHeader("Authorization") String jwt) throws Exception {
        return createIngredientCategory(req, jwt);
    }

    @PostMapping("/create-items")
    public ResponseEntity<IngredientsItem> createIngredientItemLegacy(
            @RequestBody CreateIngredientRequest req,
            @RequestHeader("Authorization") String jwt) throws Exception {
        return createIngredient(req, jwt);
    }

    @PutMapping("/update-stocks/{id}")
    public ResponseEntity<IngredientsItem> updateStockLegacy(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt) throws Exception {
        return updateStoke(id, jwt);
    }

    @GetMapping("/get-restaurants-ingredients/{restaurantId}")
    public ResponseEntity<List<IngredientsItem>> getRestaurantsIngredientsLegacy(
            @PathVariable Long restaurantId,
            @RequestHeader("Authorization") String jwt) throws Exception {
        return restaurantsIngredient(restaurantId, jwt);
    }

    @GetMapping("/get-restaurants-ingredientsCategory/{restaurantId}")
    public ResponseEntity<List<IngredientCategory>> getRestaurantsIngredientsCategoryLegacy(
            @PathVariable Long restaurantId,
            @RequestHeader("Authorization") String jwt) throws Exception {
        return restaurantsIngredientCategory(restaurantId, jwt);
    }

    @PostMapping("/category")
    public ResponseEntity<IngredientCategory> createIngredientCategory(
            @RequestBody CreateIngredientCategoryRequest req,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        if (!restaurant.getId().equals(req.getRestaurantId())) {
            throw new RestaurantException("You are not allowed to manage this restaurant");
        }

        IngredientCategory items = ingredientService.createIngredientsCategory(
                req.getName(),
                req.getRestaurantId()
        );

        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @PostMapping()
    public ResponseEntity<IngredientsItem> createIngredient(
            @RequestBody CreateIngredientRequest req,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        if (!restaurant.getId().equals(req.getRestaurantId())) {
            throw new RestaurantException("You are not allowed to manage this restaurant");
        }

        IngredientsItem item = ingredientService.createIngredientsItem(
                req.getRestaurantId(),
                req.getName(),
                req.getIngredientCategoryId()
        );

        return new ResponseEntity<>(item, HttpStatus.OK);
    }

    @PutMapping("/{id}/stoke")
    public ResponseEntity<IngredientsItem> updateStoke(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserProfileByJwt(jwt);

        // approved check only
        restaurantService.getApprovedRestaurantByUserId(user.getId());

        IngredientsItem item = ingredientService.updateStoke(id);
        return new ResponseEntity<>(item, HttpStatus.OK);
    }

    @GetMapping("/restaurant/{id}")
    public ResponseEntity<List<IngredientsItem>> restaurantsIngredient(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        if (!restaurant.getId().equals(id)) {
            throw new RestaurantException("You are not allowed to view this restaurant ingredients");
        }

        List<IngredientsItem> items = ingredientService.findRestaurantsIngredients(id);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @GetMapping("/restaurant/{id}/category")
    public ResponseEntity<List<IngredientCategory>> restaurantsIngredientCategory(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        if (!restaurant.getId().equals(id)) {
            throw new RestaurantException("You are not allowed to view this restaurant categories");
        }

        List<IngredientCategory> items = ingredientService.findIngredientsCategoryByRestaurantId(id);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }
}