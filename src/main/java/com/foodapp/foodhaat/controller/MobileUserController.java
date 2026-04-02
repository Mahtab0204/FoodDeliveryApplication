package com.foodapp.foodhaat.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.Address;
import com.foodapp.foodhaat.model.Notification;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.AddressRepository;
import com.foodapp.foodhaat.repository.NotificationRepository;
import com.foodapp.foodhaat.repository.UserRepository;
import com.foodapp.foodhaat.request.AddressRequest;
import com.foodapp.foodhaat.request.UpdateProfileRequest;
import com.foodapp.foodhaat.response.ApiResponse;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/mobile/users")
public class MobileUserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final NotificationRepository notificationRepository;

    public MobileUserController(
            UserService userService,
            UserRepository userRepository,
            AddressRepository addressRepository,
            NotificationRepository notificationRepository
    ) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<User> me(@RequestHeader("Authorization") String jwt) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me")
    public ResponseEntity<User> updateMe(
            @RequestHeader("Authorization") String jwt,
            @RequestBody UpdateProfileRequest request
    ) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus().trim());
        }
        User saved = userRepository.save(user);
        saved.setPassword(null);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/addresses")
    public ResponseEntity<List<Address>> getAddresses(@RequestHeader("Authorization") String jwt) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        List<Address> addresses = user.getAddresses() == null ? new ArrayList<>() : user.getAddresses();
        return ResponseEntity.ok(addresses);
    }

    @PostMapping("/addresses")
    public ResponseEntity<Address> addAddress(
            @RequestHeader("Authorization") String jwt,
            @RequestBody AddressRequest request
    ) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        Address address = new Address();
        address.setFullName(request.getFullName() != null ? request.getFullName() : user.getFullName());
        address.setStreetAddress(request.getStreetAddress());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        Address savedAddress = addressRepository.save(address);
        if (user.getAddresses() == null) {
            user.setAddresses(new ArrayList<>());
        }
        user.getAddresses().add(savedAddress);
        userRepository.save(user);
        return new ResponseEntity<>(savedAddress, HttpStatus.CREATED);
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<Address> updateAddress(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long addressId,
            @RequestBody AddressRequest request
    ) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        Optional<Address> optionalAddress = addressRepository.findById(addressId);
        if (optionalAddress.isEmpty()) {
            throw new RuntimeException("Address not found");
        }
        boolean belongsToUser = user.getAddresses() != null && user.getAddresses().stream()
                .anyMatch(address -> address.getId().equals(addressId));
        if (!belongsToUser) {
            throw new RuntimeException("You are not allowed to update this address");
        }

        Address address = optionalAddress.get();
        if (request.getFullName() != null) address.setFullName(request.getFullName());
        if (request.getStreetAddress() != null) address.setStreetAddress(request.getStreetAddress());
        if (request.getCity() != null) address.setCity(request.getCity());
        if (request.getState() != null) address.setState(request.getState());
        if (request.getPostalCode() != null) address.setPostalCode(request.getPostalCode());
        if (request.getCountry() != null) address.setCountry(request.getCountry());

        return ResponseEntity.ok(addressRepository.save(address));
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<ApiResponse> deleteAddress(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long addressId
    ) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        if (user.getAddresses() != null) {
            user.getAddresses().removeIf(address -> address.getId().equals(addressId));
            userRepository.save(user);
        }
        addressRepository.deleteById(addressId);
        return ResponseEntity.ok(new ApiResponse("Address removed", true));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Notification>> getMyNotifications(@RequestHeader("Authorization") String jwt) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        return ResponseEntity.ok(notificationRepository.findByCustomerId(user.getId()));
    }

    @PutMapping("/notifications/read-all")
    public ResponseEntity<ApiResponse> readAllNotifications(@RequestHeader("Authorization") String jwt) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        List<Notification> notifications = notificationRepository.findByCustomerId(user.getId());
        notifications.forEach(item -> item.setReadStatus(true));
        notificationRepository.saveAll(notifications);
        return ResponseEntity.ok(new ApiResponse("All notifications marked as read", true));
    }

    @DeleteMapping("/notifications")
    public ResponseEntity<ApiResponse> clearNotifications(@RequestHeader("Authorization") String jwt) throws UserException {
        User user = userService.findUserProfileByJwt(jwt);
        List<Notification> notifications = notificationRepository.findByCustomerId(user.getId());
        notificationRepository.deleteAll(notifications);
        return ResponseEntity.ok(new ApiResponse("Notifications cleared", true));
    }

    @GetMapping("/payment-methods")
    public ResponseEntity<List<Map<String, Object>>> paymentMethods() {
        List<Map<String, Object>> methods = new ArrayList<>();
        methods.add(method("COD", "Cash on Delivery", true));
        methods.add(method("BKASH", "bKash", true));
        methods.add(method("NAGAD", "Nagad", true));
        methods.add(method("ROCKET", "Rocket", false));
        methods.add(method("CARD", "Card", false));
        return ResponseEntity.ok(methods);
    }

    private Map<String, Object> method(String code, String name, boolean enabled) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", code);
        map.put("name", name);
        map.put("enabled", enabled);
        return map;
    }
}
