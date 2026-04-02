package com.foodapp.foodhaat.model;

import lombok.Data;

@Data
public class PaymentResponse {

    private String payment_url;
    private String message;

}