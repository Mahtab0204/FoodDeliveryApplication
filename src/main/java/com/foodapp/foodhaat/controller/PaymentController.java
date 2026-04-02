package com.foodapp.foodhaat.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.foodapp.foodhaat.model.PaymentResponse;
import com.foodapp.foodhaat.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // Stripe / generic payment link
    @PostMapping("/{orderId}/stripe")
    public ResponseEntity<PaymentResponse> generateStripePaymentLink(
            @PathVariable Long orderId) throws Exception {

        PaymentResponse response = paymentService.generatePaymentLink(orderId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Razorpay payment link
    @PostMapping("/{orderId}/razorpay")
    public ResponseEntity<PaymentResponse> generateRazorpayPaymentLink(
            @PathVariable Long orderId) throws RazorpayException, Exception {

        PaymentResponse response = paymentService.createRazorpayPaymentLink(orderId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Bangladesh-friendly unified endpoint
    @PostMapping("/{orderId}")
    public ResponseEntity<?> createPayment(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "stripe") String gateway) throws Exception {

        PaymentResponse response;

        if ("razorpay".equalsIgnoreCase(gateway)) {
            response = paymentService.createRazorpayPaymentLink(orderId);
        } else if ("stripe".equalsIgnoreCase(gateway)) {
            response = paymentService.generatePaymentLink(orderId);
        } else if ("cod".equalsIgnoreCase(gateway)) {
            Map<String, Object> codResponse = new LinkedHashMap<>();
            codResponse.put("success", true);
            codResponse.put("message", "Cash on Delivery selected");
            codResponse.put("orderId", orderId);
            codResponse.put("gateway", "COD");
            codResponse.put("currency", "BDT");
            codResponse.put("country", "Bangladesh");
            return new ResponseEntity<>(codResponse, HttpStatus.OK);
        } else {
            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Unsupported payment gateway");
            errorResponse.put("supportedGateways", new String[]{"stripe", "razorpay", "cod"});
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}