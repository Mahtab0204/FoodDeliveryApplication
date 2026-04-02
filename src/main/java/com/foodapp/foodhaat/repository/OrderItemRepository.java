package com.foodapp.foodhaat.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodapp.foodhaat.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

}
