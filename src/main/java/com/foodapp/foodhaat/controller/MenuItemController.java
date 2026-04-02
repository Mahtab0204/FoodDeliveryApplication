package com.foodapp.foodhaat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.foodapp.foodhaat.exception.FoodException;
import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.request.CreateFoodRequest;
import com.foodapp.foodhaat.service.FoodService;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/food")
public class MenuItemController {
	@Autowired
	private FoodService menuItemService;
	
	@Autowired
	private UserService userService;



    @GetMapping("/search-foods")
    public ResponseEntity<List<Food>> searchFoodLegacy(
            @RequestParam("keyword") String keyword)  {
        return searchFood(keyword);
    }

    @GetMapping("/search-foods-restaurants/{restaurantId}")
    public ResponseEntity<List<Food>> getMenuItemByRestaurantIdLegacy(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "false") boolean vegetarian,
            @RequestParam(defaultValue = "false") boolean seasonal,
            @RequestParam(defaultValue = "false") boolean nonveg,
            @RequestParam(required = false, name = "foodCategory") String foodCategory) throws FoodException {
        return getMenuItemByRestaurantId(restaurantId, vegetarian, seasonal, nonveg, foodCategory);
    }

	@GetMapping("/search")
	public ResponseEntity<List<Food>> searchFood(
			@RequestParam String name)  {
		List<Food> menuItem = menuItemService.searchFood(name);
		return ResponseEntity.ok(menuItem);
	}
	@GetMapping("/restaurant/{restaurantId}")
	public ResponseEntity<List<Food>> getMenuItemByRestaurantId(
			@PathVariable Long restaurantId,
			@RequestParam boolean vegetarian,
			@RequestParam boolean seasonal,
			@RequestParam boolean nonveg,
			@RequestParam(required = false) String food_category) throws FoodException {
		List<Food> menuItems= menuItemService.getRestaurantsFood(
				restaurantId,vegetarian,nonveg,seasonal,food_category);
		return ResponseEntity.ok(menuItems);
	}
	


}
