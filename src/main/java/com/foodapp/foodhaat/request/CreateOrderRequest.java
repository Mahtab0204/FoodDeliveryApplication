package com.foodapp.foodhaat.request;

import com.foodapp.foodhaat.model.Address;
import lombok.Data;

@Data
public class CreateOrderRequest {

    // কোন restaurant থেকে order হচ্ছে
    private Long restaurantId;

    // delivery address
    private Address deliveryAddress;

    // payment method (COD / BKASH / NAGAD)
    private String paymentMethod;

    // transaction id (bkash/nagad payment হলে)
    private String transactionId;

    // payment status (PENDING / PAID)
    private String paymentStatus;

}