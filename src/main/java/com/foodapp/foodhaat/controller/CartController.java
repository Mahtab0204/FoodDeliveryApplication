package com.foodapp.foodhaat.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.CartException;
import com.foodapp.foodhaat.exception.CartItemException;
import com.foodapp.foodhaat.exception.FoodException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Cart;
import com.foodapp.foodhaat.model.CartItem;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.request.AddCartItemRequest;
import com.foodapp.foodhaat.request.UpdateCartItemRequest;
import com.foodapp.foodhaat.service.CartSerive;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartSerive cartService;

    @Autowired
    private UserService userService;

    private User getAuthenticatedUser(String jwt) throws UserException {
        return userService.findUserProfileByJwt(jwt);
    }

    @PostMapping("/items")
    public ResponseEntity<CartItem> addItemToCart(
            @RequestBody AddCartItemRequest req,
            @RequestHeader("Authorization") String jwt)
            throws UserException, FoodException, CartException, CartItemException {

        CartItem cartItem = cartService.addItemToCart(req, jwt);
        return ResponseEntity.ok(cartItem);
    }

    @PutMapping("/items/quantity")
    public ResponseEntity<CartItem> updateCartItemQuantity(
            @RequestBody UpdateCartItemRequest req,
            @RequestHeader("Authorization") String jwt)
            throws CartItemException, CartException {

        if (req.getCartItemId() == null) {
            throw new CartItemException("Cart item id is required");
        }

        if (req.getQuantity() == null) {
            throw new CartItemException("Quantity is required");
        }

        CartItem cartItem = cartService.updateCartItemQuantity(
                req.getCartItemId(),
                req.getQuantity()
        );

        return ResponseEntity.ok(cartItem);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Cart> removeItemFromCart(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException, CartItemException {

        Cart cart = cartService.removeItemFromCart(id, jwt);
        return ResponseEntity.ok(cart);
    }


    @PutMapping("/add")
    public ResponseEntity<CartItem> addItemToCartLegacy(
            @RequestBody AddCartItemRequest req,
            @RequestHeader("Authorization") String jwt)
            throws UserException, FoodException, CartException, CartItemException {
        return addItemToCart(req, jwt);
    }

    @PutMapping("/cart-item/update")
    public ResponseEntity<CartItem> updateCartItemQuantityLegacy(
            @RequestBody UpdateCartItemRequest req,
            @RequestHeader("Authorization") String jwt)
            throws CartItemException, CartException {
        return updateCartItemQuantity(req, jwt);
    }

    @DeleteMapping("/cart-item/remove/{id}")
    public ResponseEntity<Cart> removeItemFromCartLegacy(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException, CartItemException {
        return removeItemFromCart(id, jwt);
    }

    @PutMapping("/clear")
    public ResponseEntity<Cart> clearCartLegacy(
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException {
        return clearCart(jwt);
    }

    @GetMapping("/user-cart")
    public ResponseEntity<Cart> findUserCartLegacy(
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException {
        return findUserCart(jwt);
    }

    @GetMapping
    public ResponseEntity<Cart> findUserCart(
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException {

        User user = getAuthenticatedUser(jwt);
        Cart cart = cartService.findCartByUserId(user.getId());
        return ResponseEntity.ok(cart);
    }

    @GetMapping("/total")
    public ResponseEntity<Double> calculateCartTotals(
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException {

        User user = getAuthenticatedUser(jwt);
        Cart cart = cartService.findCartByUserId(user.getId());
        Double total = cartService.calculateCartTotals(cart);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getCartSummary(
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException {

        User user = getAuthenticatedUser(jwt);
        Cart cart = cartService.findCartByUserId(user.getId());

        Double total = cartService.calculateCartTotals(cart);
        Integer totalItems = cartService.getCartItemsCount(user.getId());
        Integer totalUniqueItems = cartService.getCartUniqueItemsCount(user.getId());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("cartId", cart.getId());
        response.put("userId", user.getId());
        response.put("totalItems", totalItems);
        response.put("totalUniqueItems", totalUniqueItems);
        response.put("grandTotal", total);
        response.put("items", cart.getItems());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Cart> clearCart(
            @RequestHeader("Authorization") String jwt)
            throws UserException, CartException {

        User user = getAuthenticatedUser(jwt);
        Cart cart = cartService.clearCart(user.getId());
        return ResponseEntity.ok(cart);
    }
}