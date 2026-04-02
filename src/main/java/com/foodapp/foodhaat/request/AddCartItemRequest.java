package com.foodapp.foodhaat.request;

import java.util.List;

import lombok.Data;

@Data
public class AddCartItemRequest {

    private Long menuItemId;
    private Integer quantity;
    private List<String> ingredients;
    private String specialInstructions;
}