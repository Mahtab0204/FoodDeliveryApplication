package com.foodapp.foodhaat.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.model.IngredientCategory;
import com.foodapp.foodhaat.model.IngredientsItem;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.repository.IngredientsCategoryRepository;
import com.foodapp.foodhaat.repository.IngredientsItemRepository;

@Service
public class IngredientsServiceImplementation implements IngredientsService {

    private final IngredientsCategoryRepository ingredientsCategoryRepo;
    private final IngredientsItemRepository ingredientsItemRepository;
    private final RestaurantService restaurantService;

    public IngredientsServiceImplementation(
            IngredientsCategoryRepository ingredientsCategoryRepo,
            IngredientsItemRepository ingredientsItemRepository,
            RestaurantService restaurantService
    ) {
        this.ingredientsCategoryRepo = ingredientsCategoryRepo;
        this.ingredientsItemRepository = ingredientsItemRepository;
        this.restaurantService = restaurantService;
    }

    @Override
    public IngredientCategory createIngredientsCategory(String name, Long restaurantId) throws RestaurantException {

        IngredientCategory isExist =
                ingredientsCategoryRepo.findByRestaurantIdAndNameIgnoreCase(restaurantId, name);

        if (isExist != null) {
            return isExist;
        }

        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);

        IngredientCategory ingredientCategory = new IngredientCategory();
        ingredientCategory.setRestaurant(restaurant);
        ingredientCategory.setName(name);

        return ingredientsCategoryRepo.save(ingredientCategory);
    }

    @Override
    public IngredientCategory findIngredientsCategoryById(Long id) throws Exception {
        Optional<IngredientCategory> opt = ingredientsCategoryRepo.findById(id);

        if (opt.isEmpty()) {
            throw new Exception("Ingredient category not found");
        }

        return opt.get();
    }

    @Override
    public List<IngredientCategory> findIngredientsCategoryByRestaurantId(Long id) throws Exception {
        return ingredientsCategoryRepo.findByRestaurantId(id);
    }

    @Override
    public List<IngredientsItem> findRestaurantsIngredients(Long restaurantId) {
        return ingredientsItemRepository.findByRestaurantId(restaurantId);
    }

    @Override
    public IngredientsItem createIngredientsItem(
            Long restaurantId,
            String ingredientName,
            Long ingredientCategoryId
    ) throws Exception {

        IngredientCategory category = findIngredientsCategoryById(ingredientCategoryId);

        IngredientsItem isExist = ingredientsItemRepository.findByRestaurantIdAndNameIgnoreCase(
                restaurantId,
                ingredientName,
                category.getName()
        );

        if (isExist != null) {
            System.out.println("Ingredient item already exists");
            return isExist;
        }

        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);

        IngredientsItem item = new IngredientsItem();
        item.setName(ingredientName);
        item.setRestaurant(restaurant);
        item.setCategory(category);

        IngredientsItem savedIngredients = ingredientsItemRepository.save(item);

        if (category.getIngredients() != null) {
            category.getIngredients().add(savedIngredients);
        }

        return savedIngredients;
    }

    @Override
    public IngredientsItem updateStoke(Long id) throws Exception {
        Optional<IngredientsItem> item = ingredientsItemRepository.findById(id);

        if (item.isEmpty()) {
            throw new Exception("Ingredient not found with id " + id);
        }

        IngredientsItem ingredient = item.get();
        ingredient.setInStoke(!ingredient.isInStoke());

        return ingredientsItemRepository.save(ingredient);
    }
}