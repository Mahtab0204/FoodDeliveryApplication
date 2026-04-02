package com.foodapp.foodhaat.service;

import java.util.List;

import com.foodapp.foodhaat.exception.FoodException;
import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.model.Category;
import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.request.CreateFoodRequest;

public interface FoodService {

	public Food createFood(CreateFoodRequest req,Category category,
						   Restaurant restaurant) throws FoodException, RestaurantException;

	void deleteFood(Long foodId) throws FoodException;
	
	public List<Food> getRestaurantsFood(Long restaurantId,
			boolean isVegetarian, boolean isNonveg, boolean isSeasonal,String foodCategory) throws FoodException;
	
	public List<Food> searchFood(String keyword);
	
	public Food findFoodById(Long foodId) throws FoodException;

	public Food updateAvailibilityStatus(Long foodId) throws FoodException;
}
