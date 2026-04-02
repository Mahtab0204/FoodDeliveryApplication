package com.foodapp.foodhaat.service;

import com.foodapp.foodhaat.exception.CartException;
import com.foodapp.foodhaat.exception.CartItemException;
import com.foodapp.foodhaat.exception.FoodException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Cart;
import com.foodapp.foodhaat.model.CartItem;
import com.foodapp.foodhaat.request.AddCartItemRequest;

public interface CartSerive {

    CartItem addItemToCart(AddCartItemRequest req, String jwt)
            throws UserException, FoodException, CartException, CartItemException;

    CartItem updateCartItemQuantity(Long cartItemId, int quantity)
            throws CartItemException, CartException;

    Cart removeItemFromCart(Long cartItemId, String jwt)
            throws UserException, CartException, CartItemException;

    Double calculateCartTotals(Cart cart)
            throws CartException;

    Cart findCartById(Long id)
            throws CartException;

    Cart findCartByUserId(Long userId)
            throws CartException, UserException;

    Cart clearCart(Long userId)
            throws CartException, UserException;

    Integer getCartItemsCount(Long userId)
            throws CartException, UserException;

    Integer getCartUniqueItemsCount(Long userId)
            throws CartException, UserException;
}