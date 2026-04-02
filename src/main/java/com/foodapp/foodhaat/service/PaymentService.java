package com.foodapp.foodhaat.service;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.foodapp.foodhaat.model.PaymentResponse;

public interface PaymentService {

    PaymentResponse generatePaymentLink(Long orderId) throws StripeException;

    PaymentResponse createRazorpayPaymentLink(Long orderId) throws RazorpayException;
}