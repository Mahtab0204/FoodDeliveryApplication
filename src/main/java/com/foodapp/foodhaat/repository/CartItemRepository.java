package com.foodapp.foodhaat.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodapp.foodhaat.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {


//    CartItem findByFoodIsContaining

}
