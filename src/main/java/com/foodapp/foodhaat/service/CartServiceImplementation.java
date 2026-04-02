package com.foodapp.foodhaat.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.foodapp.foodhaat.exception.CartException;
import com.foodapp.foodhaat.exception.CartItemException;
import com.foodapp.foodhaat.exception.FoodException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Cart;
import com.foodapp.foodhaat.model.CartItem;
import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.CartItemRepository;
import com.foodapp.foodhaat.repository.CartRepository;
import com.foodapp.foodhaat.repository.FoodRepository;
import com.foodapp.foodhaat.request.AddCartItemRequest;

@Service
public class CartServiceImplementation implements CartSerive {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private FoodRepository menuItemRepository;

    @Override
    public CartItem addItemToCart(AddCartItemRequest req, String jwt)
            throws UserException, FoodException, CartException, CartItemException {

        User user = userService.findUserProfileByJwt(jwt);

        if (req.getMenuItemId() == null) {
            throw new FoodException("Menu item id is required");
        }

        if (req.getQuantity() <= 0) {
            throw new CartItemException("Quantity must be greater than 0");
        }

        Optional<Food> menuItem = menuItemRepository.findById(req.getMenuItemId());
        if (menuItem.isEmpty()) {
            throw new FoodException("Menu item not exist with id " + req.getMenuItemId());
        }

        Cart cart = findCartByUserId(user.getId());

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }

        for (CartItem cartItem : cart.getItems()) {
            boolean sameFood = cartItem.getFood() != null
                    && cartItem.getFood().getId().equals(menuItem.get().getId());

            boolean sameIngredients = areIngredientsSame(cartItem.getIngredients(), req.getIngredients());

            if (sameFood && sameIngredients) {
                int newQuantity = cartItem.getQuantity() + req.getQuantity();
                CartItem updatedItem = updateCartItemQuantity(cartItem.getId(), newQuantity);
                refreshCartTotals(cart);
                return updatedItem;
            }
        }

        CartItem newCartItem = new CartItem();
        newCartItem.setFood(menuItem.get());
        newCartItem.setQuantity(req.getQuantity());
        newCartItem.setCart(cart);
        newCartItem.setIngredients(req.getIngredients());
        newCartItem.setTotalPrice(req.getQuantity() * menuItem.get().getPrice());

        CartItem savedItem = cartItemRepository.save(newCartItem);

        cart.getItems().add(savedItem);
        refreshCartTotals(cart);

        return savedItem;
    }

    @Override
    public CartItem updateCartItemQuantity(Long cartItemId, int quantity)
            throws CartItemException, CartException {

        Optional<CartItem> cartItemOptional = cartItemRepository.findById(cartItemId);

        if (cartItemOptional.isEmpty()) {
            throw new CartItemException("Cart item not exist with id " + cartItemId);
        }

        CartItem cartItem = cartItemOptional.get();

        if (quantity <= 0) {
            Cart cart = cartItem.getCart();

            if (cart != null && cart.getItems() != null) {
                cart.getItems().remove(cartItem);
            }

            cartItemRepository.delete(cartItem);

            if (cart != null) {
                refreshCartTotals(cart);
            }

            throw new CartItemException("Cart item removed because quantity was 0 or less");
        }

        cartItem.setQuantity(quantity);
        cartItem.setTotalPrice(cartItem.getFood().getPrice() * quantity);

        CartItem updatedItem = cartItemRepository.save(cartItem);

        if (updatedItem.getCart() != null) {
            refreshCartTotals(updatedItem.getCart());
        }

        return updatedItem;
    }

    @Override
    public Cart removeItemFromCart(Long cartItemId, String jwt)
            throws UserException, CartException, CartItemException {

        User user = userService.findUserProfileByJwt(jwt);
        Cart cart = findCartByUserId(user.getId());

        Optional<CartItem> cartItemOptional = cartItemRepository.findById(cartItemId);

        if (cartItemOptional.isEmpty()) {
            throw new CartItemException("Cart item not exist with id " + cartItemId);
        }

        CartItem cartItem = cartItemOptional.get();

        if (cartItem.getCart() == null || !cartItem.getCart().getId().equals(cart.getId())) {
            throw new CartItemException("This cart item does not belong to the user's cart");
        }

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);

        refreshCartTotals(cart);

        return cart;
    }

    @Override
    public Double calculateCartTotals(Cart cart) throws CartException {
        if (cart == null) {
            throw new CartException("Cart cannot be null");
        }

        double total = 0.0;

        if (cart.getItems() != null) {
            for (CartItem cartItem : cart.getItems()) {
                if (cartItem.getFood() != null) {
                    total += cartItem.getFood().getPrice() * cartItem.getQuantity();
                }
            }
        }

        return total;
    }

    @Override
    public Cart findCartById(Long id) throws CartException {
        Optional<Cart> cart = cartRepository.findById(id);

        if (cart.isPresent()) {
            return cart.get();
        }

        throw new CartException("Cart not found with the id " + id);
    }

    @Override
    public Cart findCartByUserId(Long userId) throws CartException, UserException {
        Optional<Cart> opt = cartRepository.findByCustomer_Id(userId);

        if (opt.isPresent()) {
            return opt.get();
        }

        throw new CartException("Cart not found");
    }

    @Override
    public Cart clearCart(Long userId) throws CartException, UserException {
        Cart cart = findCartByUserId(userId);

        if (cart.getItems() != null && !cart.getItems().isEmpty()) {
            List<CartItem> itemsToRemove = new ArrayList<>(cart.getItems());

            cart.getItems().clear();
            cartRepository.save(cart);
            cartItemRepository.deleteAll(itemsToRemove);
        }

        refreshCartTotals(cart);
        return cart;
    }

    @Override
    public Integer getCartItemsCount(Long userId) throws CartException, UserException {
        Cart cart = findCartByUserId(userId);

        int totalItems = 0;

        if (cart.getItems() != null) {
            for (CartItem item : cart.getItems()) {
                totalItems += item.getQuantity();
            }
        }

        return totalItems;
    }

    @Override
    public Integer getCartUniqueItemsCount(Long userId) throws CartException, UserException {
        Cart cart = findCartByUserId(userId);

        if (cart.getItems() == null) {
            return 0;
        }

        return cart.getItems().size();
    }

    private void refreshCartTotals(Cart cart) throws CartException {
        if (cart == null) {
            throw new CartException("Cart cannot be null");
        }

        Double total = calculateCartTotals(cart);

        // যদি Cart entity তে total field থাকে, uncomment করো
        // cart.setTotal(total);

        cartRepository.save(cart);
    }

    private boolean areIngredientsSame(List<String> existingIngredients, List<String> newIngredients) {
        if (existingIngredients == null && newIngredients == null) {
            return true;
        }

        if (existingIngredients == null || newIngredients == null) {
            return false;
        }

        if (existingIngredients.size() != newIngredients.size()) {
            return false;
        }

        for (int i = 0; i < existingIngredients.size(); i++) {
            if (!Objects.equals(existingIngredients.get(i), newIngredients.get(i))) {
                return false;
            }
        }

        return true;
    }
}