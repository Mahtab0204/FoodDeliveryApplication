package com.foodapp.foodhaat.service;

import java.util.List;

import com.foodapp.foodhaat.exception.FoodException;
import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.model.IngredientCategory;
import com.foodapp.foodhaat.model.IngredientsItem;
import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.repository.IngredientsCategoryRepository;

public interface IngredientsService {
	
	public IngredientCategory createIngredientsCategory(
			String name,Long restaurantId) throws RestaurantException;

	public IngredientCategory findIngredientsCategoryById(Long id) throws Exception;

	public List<IngredientCategory> findIngredientsCategoryByRestaurantId(Long id) throws Exception;
	
	public List<IngredientsItem> findRestaurantsIngredients(
			Long restaurantId);

	
	public IngredientsItem createIngredientsItem(Long restaurantId, 
			String ingredientName,Long ingredientCategoryId) throws Exception;

	public IngredientsItem updateStoke(Long id) throws Exception;
	
}
