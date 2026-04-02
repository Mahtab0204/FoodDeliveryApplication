package com.foodapp.foodhaat.service;

import java.util.List;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.foodapp.foodhaat.exception.CartException;
import com.foodapp.foodhaat.exception.OrderException;
import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Order;
import com.foodapp.foodhaat.model.PaymentResponse;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.request.CreateOrderRequest;

public interface OrderService {

    public PaymentResponse createOrder(CreateOrderRequest order, User user)
            throws UserException, RestaurantException, CartException, StripeException, RazorpayException;

    public Order updateOrder(Long orderId, String orderStatus) throws OrderException;

    public void cancelOrder(Long orderId) throws OrderException;

    public List<Order> getUserOrders(Long userId) throws OrderException;

    public List<Order> getOrdersOfRestaurant(Long restaurantId, String orderStatus)
            throws OrderException, RestaurantException;

    public Order findOrderById(Long orderId) throws OrderException;
}