package com.foodapp.foodhaat.request;

import java.util.List;

import lombok.Data;

@Data
public class OwnerRestaurantSetupRequest {
    private String restaurantName;
    private String description;
    private String cuisineType;
    private String openingTime;
    private String email;
    private String mobile;
    private String ownerName;
    private String streetAddress;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String country;
    private String image;
    private String twitter;
    private String instagram;
    private List<String> images;
}
