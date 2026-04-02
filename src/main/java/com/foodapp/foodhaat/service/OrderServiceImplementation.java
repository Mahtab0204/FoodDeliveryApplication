package com.foodapp.foodhaat.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.foodapp.foodhaat.exception.CartException;
import com.foodapp.foodhaat.exception.OrderException;
import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Address;
import com.foodapp.foodhaat.model.Cart;
import com.foodapp.foodhaat.model.CartItem;
import com.foodapp.foodhaat.model.Order;
import com.foodapp.foodhaat.model.OrderItem;
import com.foodapp.foodhaat.model.Payment;
import com.foodapp.foodhaat.model.PaymentResponse;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.AddressRepository;
import com.foodapp.foodhaat.repository.OrderItemRepository;
import com.foodapp.foodhaat.repository.OrderRepository;
import com.foodapp.foodhaat.repository.PaymentRepository;
import com.foodapp.foodhaat.repository.RestaurantRepository;
import com.foodapp.foodhaat.repository.UserRepository;
import com.foodapp.foodhaat.request.CreateOrderRequest;

@Service
public class OrderServiceImplementation implements OrderService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private CartSerive cartService;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentService paymentSerive;

    @Autowired
    private NotificationService notificationService;

    @Override
    public PaymentResponse createOrder(CreateOrderRequest order, User user)
            throws UserException, RestaurantException, CartException, StripeException, RazorpayException {

        Address shippAddress = order.getDeliveryAddress();
        Address savedAddress = addressRepository.save(shippAddress);

        if (!user.getAddresses().contains(savedAddress)) {
            user.getAddresses().add(savedAddress);
        }

        userRepository.save(user);

        Optional<Restaurant> restaurant = restaurantRepository.findById(order.getRestaurantId());
        if (restaurant.isEmpty()) {
            throw new RestaurantException("Restaurant not found with id " + order.getRestaurantId());
        }

        Cart cart = cartService.findCartByUserId(user.getId());

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new CartException("Cart is empty");
        }

        Order createdOrder = new Order();
        createdOrder.setCustomer(user);
        createdOrder.setDeliveryAddress(savedAddress);
        createdOrder.setCreatedAt(new Date());
        createdOrder.setOrderStatus("PENDING");
        createdOrder.setRestaurant(restaurant.get());

        // payment info
        createdOrder.setPaymentMethod(order.getPaymentMethod());
        createdOrder.setTransactionId(order.getTransactionId());
        createdOrder.setPaymentStatus(order.getPaymentStatus());

        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setFood(cartItem.getFood());
            orderItem.setIngredients(cartItem.getIngredients());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setTotalPrice(cartItem.getFood().getPrice() * cartItem.getQuantity());

            OrderItem savedOrderItem = orderItemRepository.save(orderItem);
            orderItems.add(savedOrderItem);
        }

        Double totalPrice = cartService.calculateCartTotals(cart);

        createdOrder.setTotalAmount(totalPrice.longValue());
        createdOrder.setItems(orderItems);
        createdOrder.setTotalItem(orderItems.size());
        createdOrder.setTotalPrice(totalPrice.intValue());

        Order savedOrder = orderRepository.save(createdOrder);

        // payment table এ data save হবে এখানে
        Payment payment = new Payment();
        payment.setCreatedAt(new Date());
        payment.setPaymentMethod(order.getPaymentMethod());
        payment.setPaymentStatus(order.getPaymentStatus());
        payment.setTransactionId(order.getTransactionId());
        payment.setTotalAmount(savedOrder.getTotalAmount());
        payment.setOrder(savedOrder);

        Payment savedPayment = paymentRepository.save(payment);

        savedOrder.setPayment(savedPayment);
        orderRepository.save(savedOrder);

        restaurant.get().getOrders().add(savedOrder);
        restaurantRepository.save(restaurant.get());

        cartService.clearCart(user.getId());

        PaymentResponse response = new PaymentResponse();

        String paymentMethod = order.getPaymentMethod() != null
                ? order.getPaymentMethod().toUpperCase()
                : "COD";

        if (paymentMethod.equals("COD")) {
            response.setMessage("Order placed successfully with Cash on Delivery");
            response.setPayment_url(null);
        } else if (paymentMethod.equals("BKASH")) {
            response.setMessage("Order placed successfully with bKash");
            response.setPayment_url(null);
        } else if (paymentMethod.equals("NAGAD")) {
            response.setMessage("Order placed successfully with Nagad");
            response.setPayment_url(null);
        } else if (paymentMethod.equals("RAZORPAY")) {
            response = paymentSerive.createRazorpayPaymentLink(savedOrder.getId());
        } else if (paymentMethod.equals("STRIPE")) {
            response = paymentSerive.generatePaymentLink(savedOrder.getId());
        } else {
            response.setMessage("Order placed successfully");
            response.setPayment_url(null);
        }

        return response;
    }

    @Override
    public void cancelOrder(Long orderId) throws OrderException {
        Order order = findOrderById(orderId);

        if (order == null) {
            throw new OrderException("Order not found with the id " + orderId);
        }

        orderRepository.deleteById(orderId);
    }

    @Override
    public Order findOrderById(Long orderId) throws OrderException {
        Optional<Order> order = orderRepository.findById(orderId);

        if (order.isPresent()) {
            return order.get();
        }

        throw new OrderException("Order not found with the id " + orderId);
    }

    @Override
    public List<Order> getUserOrders(Long userId) throws OrderException {
        return orderRepository.findAllUserOrders(userId);
    }

    @Override
    public List<Order> getOrdersOfRestaurant(Long restaurantId, String orderStatus)
            throws OrderException, RestaurantException {

        List<Order> orders = orderRepository.findOrdersByRestaurantId(restaurantId);

        if (orderStatus != null && !orderStatus.isEmpty()) {
            orders = orders.stream()
                    .filter(orderData -> orderData.getOrderStatus().equals(orderStatus))
                    .collect(Collectors.toList());
        }

        return orders;
    }

    @Override
    public Order updateOrder(Long orderId, String orderStatus) throws OrderException {
        Order order = findOrderById(orderId);

        if (orderStatus.equals("OUT_FOR_DELIVERY")
                || orderStatus.equals("DELIVERED")
                || orderStatus.equals("COMPLETED")
                || orderStatus.equals("PENDING")) {

            order.setOrderStatus(orderStatus);
            notificationService.sendOrderStatusNotification(order);
            return orderRepository.save(order);
        } else {
            throw new OrderException("Please Select A Valid Order Status");
        }
    }
}