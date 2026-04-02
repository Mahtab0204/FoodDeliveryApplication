package com.foodapp.foodhaat.service;

public interface EmailService {
    void sendVerificationEmail(String toEmail, String code);
}