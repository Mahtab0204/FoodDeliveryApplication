package com.foodapp.foodhaat.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Address;
import com.foodapp.foodhaat.model.Category;
import com.foodapp.foodhaat.model.ContactInformation;
import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.model.Order;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.Review;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.AddressRepository;
import com.foodapp.foodhaat.repository.FoodRepository;
import com.foodapp.foodhaat.repository.OrderRepository;
import com.foodapp.foodhaat.repository.RestaurantRepository;
import com.foodapp.foodhaat.repository.ReviewRepository;
import com.foodapp.foodhaat.request.CreateFoodRequest;
import com.foodapp.foodhaat.request.OwnerRestaurantSetupRequest;
import com.foodapp.foodhaat.request.ReplyReviewRequest;
import com.foodapp.foodhaat.response.ApiResponse;
import com.foodapp.foodhaat.service.CategoryService;
import com.foodapp.foodhaat.service.FoodService;
import com.foodapp.foodhaat.service.OrderService;
import com.foodapp.foodhaat.service.RestaurantService;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/mobile/owner")
public class MobileOwnerController {

    private final UserService userService;
    private final RestaurantRepository restaurantRepository;
    private final AddressRepository addressRepository;
    private final RestaurantService restaurantService;
    private final FoodService foodService;
    private final FoodRepository foodRepository;
    private final CategoryService categoryService;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final ReviewRepository reviewRepository;

    public MobileOwnerController(
            UserService userService,
            RestaurantRepository restaurantRepository,
            AddressRepository addressRepository,
            RestaurantService restaurantService,
            FoodService foodService,
            FoodRepository foodRepository,
            CategoryService categoryService,
            OrderRepository orderRepository,
            OrderService orderService,
            ReviewRepository reviewRepository
    ) {
        this.userService = userService;
        this.restaurantRepository = restaurantRepository;
        this.addressRepository = addressRepository;
        this.restaurantService = restaurantService;
        this.foodService = foodService;
        this.foodRepository = foodRepository;
        this.categoryService = categoryService;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/restaurant")
    public ResponseEntity<Restaurant> getMyRestaurant(@RequestHeader("Authorization") String jwt) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantRepository.findByOwnerId(user.getId());
        return ResponseEntity.ok(restaurant);
    }

    @PostMapping("/restaurant")
    public ResponseEntity<Restaurant> setupRestaurant(
            @RequestHeader("Authorization") String jwt,
            @RequestBody OwnerRestaurantSetupRequest request
    ) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant existing = restaurantRepository.findByOwnerId(user.getId());
        if (existing != null) {
            return ResponseEntity.ok(updateRestaurant(jwt, request).getBody());
        }

        Address address = buildAddress(request);
        addressRepository.save(address);

        ContactInformation contactInformation = new ContactInformation(
                request.getEmail(),
                request.getMobile(),
                request.getTwitter(),
                request.getInstagram()
        );

        Restaurant restaurant = new Restaurant();
        restaurant.setOwner(user);
        restaurant.setName(request.getRestaurantName());
        restaurant.setDescription(request.getDescription());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setAddress(address);
        restaurant.setContactInformation(contactInformation);
        restaurant.setOpeningHours(request.getOpeningTime());
        restaurant.setRegistrationDate(LocalDateTime.now());
        restaurant.setOpen(false);
        restaurant.setStatus("PENDING");
        restaurant.setImages(request.getImages() != null ? request.getImages() : new ArrayList<>());

        if ((restaurant.getImages() == null || restaurant.getImages().isEmpty()) && request.getImage() != null) {
            restaurant.setImages(List.of(request.getImage()));
        }

        return new ResponseEntity<>(restaurantRepository.save(restaurant), HttpStatus.CREATED);
    }

    @PutMapping("/restaurant")
    public ResponseEntity<Restaurant> updateRestaurant(
            @RequestHeader("Authorization") String jwt,
            @RequestBody OwnerRestaurantSetupRequest request
    ) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantRepository.findByOwnerId(user.getId());

        if (restaurant == null) {
            throw new RuntimeException("Restaurant profile not found");
        }

        if (request.getRestaurantName() != null) restaurant.setName(request.getRestaurantName());
        if (request.getDescription() != null) restaurant.setDescription(request.getDescription());
        if (request.getCuisineType() != null) restaurant.setCuisineType(request.getCuisineType());
        if (request.getOpeningTime() != null) restaurant.setOpeningHours(request.getOpeningTime());

        restaurant.setStatus("PENDING");
        restaurant.setOpen(false);

        Address address = restaurant.getAddress() != null ? restaurant.getAddress() : new Address();
        if (request.getOwnerName() != null) address.setFullName(request.getOwnerName());
        if (request.getStreetAddress() != null) address.setStreetAddress(request.getStreetAddress());
        if (request.getCity() != null) address.setCity(request.getCity());
        if (request.getStateProvince() != null) address.setState(request.getStateProvince());
        if (request.getPostalCode() != null) address.setPostalCode(request.getPostalCode());
        if (request.getCountry() != null) address.setCountry(request.getCountry());

        addressRepository.save(address);
        restaurant.setAddress(address);

        ContactInformation contact = restaurant.getContactInformation() != null
                ? restaurant.getContactInformation()
                : new ContactInformation();

        if (request.getEmail() != null) contact.setEmail(request.getEmail());
        if (request.getMobile() != null) contact.setMobile(request.getMobile());
        if (request.getTwitter() != null) contact.setTwitter(request.getTwitter());
        if (request.getInstagram() != null) contact.setInstagram(request.getInstagram());

        restaurant.setContactInformation(contact);

        if (request.getImages() != null && !request.getImages().isEmpty()) {
            restaurant.setImages(request.getImages());
        } else if (request.getImage() != null) {
            restaurant.setImages(List.of(request.getImage()));
        }

        return ResponseEntity.ok(restaurantRepository.save(restaurant));
    }

    @GetMapping("/foods")
    public ResponseEntity<List<Food>> getMyFoods(@RequestHeader("Authorization") String jwt)
            throws UserException, RestaurantException {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());
        return ResponseEntity.ok(foodRepository.findByRestaurantId(restaurant.getId()));
    }

    @PostMapping("/foods")
    public ResponseEntity<Food> createFood(
            @RequestHeader("Authorization") String jwt,
            @RequestBody CreateFoodRequest request
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        request.setRestaurantId(restaurant.getId());

        Category category = request.getCategory();

        if (category == null || category.getName() == null || category.getName().isBlank()) {
            category = new Category();
            category.setName("General");
        }

        Category savedCategory = categoryService.createCategory(category.getName(), user.getId());

        Food saved = foodService.createFood(request, savedCategory, restaurant);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/foods/{foodId}")
    public ResponseEntity<Food> updateFood(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long foodId,
            @RequestBody CreateFoodRequest request
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        if (food.getRestaurant() == null || !food.getRestaurant().getId().equals(restaurant.getId())) {
            throw new RuntimeException("You are not allowed to update this food");
        }

        if (request.getName() != null) food.setName(request.getName());
        if (request.getDescription() != null) food.setDescription(request.getDescription());
        if (request.getPrice() != null) food.setPrice(request.getPrice());
        if (request.getImages() != null) food.setImages(request.getImages());
        if (request.getIngredients() != null) food.setIngredients(request.getIngredients());

        food.setSeasonal(request.isSeasonal());
        food.setVegetarian(request.isVegetarian());

        if (request.getCategory() != null
                && request.getCategory().getName() != null
                && !request.getCategory().getName().isBlank()) {

            Category category = categoryService.createCategory(
                    request.getCategory().getName(),
                    user.getId()
            );
            food.setFoodCategory(category);
        }

        return ResponseEntity.ok(foodRepository.save(food));
    }

    @PatchMapping("/foods/{foodId}/availability")
    public ResponseEntity<Food> toggleAvailability(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long foodId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        restaurantService.getApprovedRestaurantByUserId(user.getId());
        return ResponseEntity.ok(foodService.updateAvailibilityStatus(foodId));
    }

    @DeleteMapping("/foods/{foodId}")
    public ResponseEntity<ApiResponse> deleteFood(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long foodId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        restaurantService.getApprovedRestaurantByUserId(user.getId());
        foodService.deleteFood(foodId);
        return ResponseEntity.ok(new ApiResponse("Food deleted", true));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> ownerOrders(
            @RequestHeader("Authorization") String jwt,
            @RequestParam(required = false) String status
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());
        return ResponseEntity.ok(orderService.getOrdersOfRestaurant(restaurant.getId(), status));
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long orderId,
            @RequestParam String status
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        restaurantService.getApprovedRestaurantByUserId(user.getId());

        String normalized = normalizeStatus(status);

        if ("CANCELLED".equals(normalized) || "HOLD".equals(normalized)) {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            order.setOrderStatus(normalized);
            return ResponseEntity.ok(orderRepository.save(order));
        }

        return ResponseEntity.ok(orderService.updateOrder(orderId, normalized));
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> ownerReviews(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());
        return ResponseEntity.ok(reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurant.getId()));
    }

    @PostMapping("/reviews/{reviewId}/reply")
    public ResponseEntity<Map<String, Object>> replyToReview(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long reviewId,
            @RequestBody ReplyReviewRequest request
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (review.getRestaurant() == null || !review.getRestaurant().getId().equals(restaurant.getId())) {
            throw new RuntimeException("You are not allowed to reply this review");
        }

        review.setOwnerReply(request.getOwnerReply());
        reviewRepository.save(review);

        Map<String, Object> response = new HashMap<>();
        response.put("reviewId", reviewId);
        response.put("ownerReply", request.getOwnerReply());
        response.put("message", "Owner reply saved successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Restaurant restaurant = restaurantService.getApprovedRestaurantByUserId(user.getId());

        List<Order> orders = orderRepository.findOrdersByRestaurantId(restaurant.getId());
        List<Food> foods = foodRepository.findByRestaurantId(restaurant.getId());
        List<Review> reviews = reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurant.getId());

        long pending = orders.stream()
                .filter(o -> "PENDING".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        long delivered = orders.stream()
                .filter(o -> "DELIVERED".equalsIgnoreCase(o.getOrderStatus())
                        || "COMPLETED".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        long outForDelivery = orders.stream()
                .filter(o -> "OUT_FOR_DELIVERY".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        long cancelled = orders.stream()
                .filter(o -> "CANCELLED".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        long totalRevenue = orders.stream()
                .filter(o -> "DELIVERED".equalsIgnoreCase(o.getOrderStatus())
                        || "COMPLETED".equalsIgnoreCase(o.getOrderStatus()))
                .mapToLong(o -> o.getTotalAmount() == null ? 0L : o.getTotalAmount())
                .sum();

        double averageRating = reviews.isEmpty()
                ? 0.0
                : reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);

        Map<String, Object> map = new HashMap<>();
        map.put("restaurant", restaurant);
        map.put("totalFoods", foods.size());
        map.put("totalOrders", orders.size());
        map.put("pendingOrders", pending);
        map.put("runningOrders", outForDelivery);
        map.put("completedOrders", delivered);
        map.put("cancelledOrders", cancelled);
        map.put("totalRevenue", totalRevenue);
        map.put("averageRating", Math.round(averageRating * 10.0) / 10.0);
        map.put("totalReviews", reviews.size());

        return ResponseEntity.ok(map);
    }

    private Address buildAddress(OwnerRestaurantSetupRequest request) {
        Address address = new Address();
        address.setFullName(request.getOwnerName());
        address.setStreetAddress(request.getStreetAddress());
        address.setCity(request.getCity());
        address.setState(request.getStateProvince());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        return address;
    }

    private String normalizeStatus(String status) {
        String s = status == null ? "PENDING" : status.trim().toUpperCase();

        switch (s) {
            case "ACCEPTED":
                return "PENDING";
            case "ON_THE_WAY":
            case "OUT_FOR_DELIVERY":
                return "OUT_FOR_DELIVERY";
            case "DELIVERED":
            case "COMPLETED":
                return "DELIVERED";
            case "CANCELLED":
                return "CANCELLED";
            case "HOLD":
                return "PENDING";
            default:
                return s;
        }
    }
}