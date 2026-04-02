package com.foodapp.foodhaat.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RequestParam;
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
@RequestMapping({"/api/admin", "/api/admin/order"})
public class AdminOrderController {
	
	@Autowired
	private OrderService orderService;
	
	@Autowired
	private UserService userService;
	
	

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<Order>> getAllRestaurantOrdersLegacy(
            @PathVariable Long restaurantId,
            @RequestParam(required = false, name = "orderStatus") String orderStatus) throws OrderException, RestaurantException {
        return getAllRestaurantOrders(restaurantId, orderStatus);
    }

    @PutMapping("/update/{orderId}/{orderStatus}")
    public ResponseEntity<Order> updateOrdersLegacy(@PathVariable Long orderId,@PathVariable String orderStatus) throws OrderException, RestaurantException{
        return updateOrders(orderId, orderStatus);
    }

    @DeleteMapping("/order/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable Long orderId) throws OrderException{
    	if(orderId!=null) {
    		orderService.cancelOrder(orderId);
    	return ResponseEntity.ok("Order deleted with id)"+orderId);
    }else return new ResponseEntity<String>(HttpStatus.BAD_REQUEST) ;
    }
    
    
    @GetMapping("/order/restaurant/{restaurantId}")
    public ResponseEntity<List<Order>> getAllRestaurantOrders(
    		@PathVariable Long restaurantId,
    		@RequestParam(required = false) String order_status) throws OrderException, RestaurantException{
    	
    		List<Order> orders = orderService.
    				getOrdersOfRestaurant(restaurantId,order_status);
    		
//    		System.out.println("ORDER STATUS----- "+orderStatus);
    		return ResponseEntity.ok(orders);
    		
    	
    	
    }
    
    @PutMapping("/orders/{orderId}/{orderStatus}")
    public ResponseEntity<Order> updateOrders(@PathVariable Long orderId,@PathVariable String orderStatus) throws OrderException, RestaurantException{
    	
    		Order orders = orderService.updateOrder(orderId, orderStatus);
    		return ResponseEntity.ok(orders);
    		
    }

}
