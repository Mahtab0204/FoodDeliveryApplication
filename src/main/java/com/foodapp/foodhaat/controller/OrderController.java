package com.foodapp.foodhaat.controller;

import java.util.List;

import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stripe.exception.StripeException;
import com.foodapp.foodhaat.exception.CartException;
import com.foodapp.foodhaat.exception.OrderException;
import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Order;
import com.foodapp.foodhaat.model.PaymentResponse;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.request.CreateOrderRequest;
import com.foodapp.foodhaat.service.OrderService;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api")
public class OrderController {
	@Autowired
	private OrderService orderService;
	@Autowired
	private UserService userService;
	

    @PostMapping("/order/create-order")
    public ResponseEntity<PaymentResponse> createOrderLegacy(@RequestBody CreateOrderRequest order,
            @RequestHeader("Authorization") String jwt)
            throws UserException, RestaurantException, CartException, StripeException, OrderException, RazorpayException {
        return createOrder(order, jwt);
    }

    @PostMapping("/order")
	public ResponseEntity<PaymentResponse>  createOrder(@RequestBody CreateOrderRequest order,
			@RequestHeader("Authorization") String jwt)
            throws UserException, RestaurantException,
            CartException,
            StripeException,
            OrderException, RazorpayException {
		User user=userService.findUserProfileByJwt(jwt);
		System.out.println("req user "+user.getEmail());
    	if(order!=null) {
			PaymentResponse res = orderService.createOrder(order,user);
			return ResponseEntity.ok(res);
			
    	}else throw new OrderException("Please provide valid request body");
		
    }
    
 
    
    @GetMapping("/order/user")
    public ResponseEntity<List<Order>> getAllUserOrders(	@RequestHeader("Authorization") String jwt) throws OrderException, UserException{
    
    	User user=userService.findUserProfileByJwt(jwt);
    	
    	if(user.getId()!=null) {
    	List<Order> userOrders = orderService.getUserOrders(user.getId());
    	return ResponseEntity.ok(userOrders);
    	}else {
    		return new ResponseEntity<List<Order>>(HttpStatus.BAD_REQUEST);
    	}
    }
    

    

	
}
