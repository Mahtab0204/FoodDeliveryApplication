package com.foodapp.foodhaat.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.foodapp.foodhaat.model.Food;

public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findByRestaurantId(Long restaurantId);

    @Query("SELECT f FROM Food f WHERE " +
            "(LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(f.foodCategory.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND f.restaurant IS NOT NULL")
    List<Food> searchByNameOrCategory(@Param("keyword") String keyword);

    List<Food> findTop6ByNameContainingIgnoreCase(String name);

    List<Food> findTop6ByOrderByIdDesc();

    @Query("SELECT f FROM Food f WHERE (" +
            "LOWER(f.name) LIKE LOWER(CONCAT('%', :k1, '%')) OR " +
            "LOWER(f.name) LIKE LOWER(CONCAT('%', :k2, '%')) OR " +
            "LOWER(f.name) LIKE LOWER(CONCAT('%', :k3, '%')) OR " +
            "LOWER(f.name) LIKE LOWER(CONCAT('%', :k4, '%')) OR " +
            "LOWER(f.foodCategory.name) LIKE LOWER(CONCAT('%', :k1, '%')) OR " +
            "LOWER(f.foodCategory.name) LIKE LOWER(CONCAT('%', :k2, '%')) OR " +
            "LOWER(f.foodCategory.name) LIKE LOWER(CONCAT('%', :k3, '%')) OR " +
            "LOWER(f.foodCategory.name) LIKE LOWER(CONCAT('%', :k4, '%'))" +
            ") AND f.restaurant IS NOT NULL")
    List<Food> findRecommendedFoods(
            @Param("k1") String k1,
            @Param("k2") String k2,
            @Param("k3") String k3,
            @Param("k4") String k4
    );
}