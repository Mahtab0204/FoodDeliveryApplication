package com.foodapp.foodhaat.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.foodapp.foodhaat.model.Notification;
import com.foodapp.foodhaat.model.Order;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.NotificationRepository;

@Service
public class NotificationServiceImplementation implements NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationServiceImplementation(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Notification sendOrderStatusNotification(Order order) {
        Notification notification = new Notification();
        notification.setTitle("Order Update");
        notification.setType("order");
        notification.setMessage("Your order is " + order.getOrderStatus() + ". Order ID is - " + order.getId());
        notification.setCustomer(order.getCustomer());
        notification.setRestaurant(order.getRestaurant());
        notification.setSentAt(new Date());
        notification.setReadStatus(false);

        return notificationRepository.save(notification);
    }

    @Override
    public void sendRestaurantNotification(Restaurant restaurant, String message) {
        // later implement if needed
    }

    @Override
    public void sendPromotionalNotification(User user, String message) {
        // later implement if needed
    }

    @Override
    public List<Notification> findUsersNotification(Long userId) {
        return notificationRepository.findByCustomerId(userId);
    }
}