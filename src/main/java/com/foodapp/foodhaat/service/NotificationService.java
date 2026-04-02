package com.foodapp.foodhaat.service;

import java.util.List;

import com.foodapp.foodhaat.model.Notification;
import com.foodapp.foodhaat.model.Order;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;

public interface NotificationService {

    Notification sendOrderStatusNotification(Order order);

    void sendRestaurantNotification(Restaurant restaurant, String message);

    void sendPromotionalNotification(User user, String message);

    List<Notification> findUsersNotification(Long userId);
}