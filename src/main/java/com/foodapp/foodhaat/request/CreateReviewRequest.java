package com.foodapp.foodhaat.request;

import lombok.Data;

@Data
public class CreateReviewRequest {

    private Long restaurantId;
    private Long foodId;
    private int rating;
    private String comment;
}