package com.foodapp.foodhaat.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.dto.RestaurantDto;
import com.foodapp.foodhaat.model.Address;
import com.foodapp.foodhaat.model.Restaurant;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.AddressRepository;
import com.foodapp.foodhaat.repository.RestaurantRepository;
import com.foodapp.foodhaat.repository.UserRepository;
import com.foodapp.foodhaat.request.CreateRestaurantRequest;

@Service
public class RestaurantServiceImplementation implements RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Restaurant createRestaurant(CreateRestaurantRequest req, User user) {
        Address address = new Address();
        address.setCity(req.getAddress().getCity());
        address.setCountry(req.getAddress().getCountry());
        address.setFullName(req.getAddress().getFullName());
        address.setPostalCode(req.getAddress().getPostalCode());
        address.setState(req.getAddress().getState());
        address.setStreetAddress(req.getAddress().getStreetAddress());

        Address savedAddress = addressRepository.save(address);

        Restaurant restaurant = new Restaurant();
        restaurant.setAddress(savedAddress);
        restaurant.setContactInformation(req.getContactInformation());
        restaurant.setCuisineType(req.getCuisineType());
        restaurant.setDescription(req.getDescription());
        restaurant.setImages(req.getImages());
        restaurant.setName(req.getName());
        restaurant.setOpeningHours(req.getOpeningHours());
        restaurant.setRegistrationDate(req.getRegistrationDate());
        restaurant.setOwner(user);
        restaurant.setStatus("PENDING");
        restaurant.setOpen(false);

        return restaurantRepository.save(restaurant);
    }

    @Override
    public Restaurant updateRestaurant(Long restaurantId, CreateRestaurantRequest updatedReq)
            throws RestaurantException {

        Restaurant restaurant = findRestaurantById(restaurantId);

        if (updatedReq.getCuisineType() != null) {
            restaurant.setCuisineType(updatedReq.getCuisineType());
        }

        if (updatedReq.getDescription() != null) {
            restaurant.setDescription(updatedReq.getDescription());
        }

        if (updatedReq.getName() != null) {
            restaurant.setName(updatedReq.getName());
        }

        if (updatedReq.getImages() != null) {
            restaurant.setImages(updatedReq.getImages());
        }

        if (updatedReq.getOpeningHours() != null) {
            restaurant.setOpeningHours(updatedReq.getOpeningHours());
        }

        if (updatedReq.getAddress() != null) {
            Address address = restaurant.getAddress();

            if (address == null) {
                address = new Address();
            }

            if (updatedReq.getAddress().getCity() != null) {
                address.setCity(updatedReq.getAddress().getCity());
            }

            if (updatedReq.getAddress().getCountry() != null) {
                address.setCountry(updatedReq.getAddress().getCountry());
            }

            if (updatedReq.getAddress().getFullName() != null) {
                address.setFullName(updatedReq.getAddress().getFullName());
            }

            if (updatedReq.getAddress().getPostalCode() != null) {
                address.setPostalCode(updatedReq.getAddress().getPostalCode());
            }

            if (updatedReq.getAddress().getState() != null) {
                address.setState(updatedReq.getAddress().getState());
            }

            if (updatedReq.getAddress().getStreetAddress() != null) {
                address.setStreetAddress(updatedReq.getAddress().getStreetAddress());
            }

            Address savedAddress = addressRepository.save(address);
            restaurant.setAddress(savedAddress);
        }

        return restaurantRepository.save(restaurant);
    }

    @Override
    public Restaurant findRestaurantById(Long restaurantId) throws RestaurantException {
        Optional<Restaurant> restaurant = restaurantRepository.findById(restaurantId);

        if (restaurant.isPresent()) {
            return restaurant.get();
        }

        throw new RestaurantException("Restaurant with id " + restaurantId + " not found");
    }

    @Override
    public void deleteRestaurant(Long restaurantId) throws RestaurantException {
        Restaurant restaurant = findRestaurantById(restaurantId);

        if (restaurant != null) {
            restaurantRepository.delete(restaurant);
            return;
        }

        throw new RestaurantException("Restaurant with id " + restaurantId + " not found");
    }

    @Override
    public List<Restaurant> getAllRestaurant() {
        return restaurantRepository.findAll();
    }

    @Override
    public List<Restaurant> getApprovedRestaurants() {
        return restaurantRepository.findByStatus("APPROVED");
    }

    @Override
    public Restaurant getRestaurantsByUserId(Long userId) throws RestaurantException {
        Restaurant restaurant = restaurantRepository.findByOwnerId(userId);

        if (restaurant == null) {
            throw new RestaurantException("Restaurant not found for this owner");
        }

        return restaurant;
    }

    @Override
    public Restaurant getApprovedRestaurantByUserId(Long userId) throws RestaurantException {
        Restaurant restaurant = restaurantRepository.findByOwnerId(userId);

        if (restaurant == null) {
            throw new RestaurantException("Restaurant not found for this owner");
        }

        if (!"APPROVED".equalsIgnoreCase(restaurant.getStatus())) {
            throw new RestaurantException("Your restaurant is pending approval from Super Admin");
        }

        return restaurant;
    }

    @Override
    public List<Restaurant> searchRestaurant(String keyword) {
        return restaurantRepository.findBySearchQuery(keyword);
    }

    @Override
    public RestaurantDto addToFavorites(Long restaurantId, User user) throws RestaurantException {
        Restaurant restaurant = findRestaurantById(restaurantId);

        RestaurantDto dto = new RestaurantDto();
        dto.setId(restaurant.getId());
        dto.setTitle(restaurant.getName());
        dto.setDescription(restaurant.getDescription());
        dto.setImages(restaurant.getImages());

        List<RestaurantDto> favorites = user.getFavorites();

        if (favorites == null) {
            favorites = new ArrayList<>();
            user.setFavorites(favorites);
        }

        boolean isFavorited = false;

        for (RestaurantDto favorite : favorites) {
            if (favorite.getId().equals(restaurantId)) {
                isFavorited = true;
                break;
            }
        }

        if (isFavorited) {
            favorites.removeIf(favorite -> favorite.getId().equals(restaurantId));
        } else {
            favorites.add(dto);
        }

        userRepository.save(user);
        return dto;
    }

    @Override
    public Restaurant updateRestaurantStatus(Long id) throws RestaurantException {
        Restaurant restaurant = findRestaurantById(id);
        restaurant.setOpen(!restaurant.isOpen());
        return restaurantRepository.save(restaurant);
    }
}