package com.foodapp.foodhaat.service;

public interface EmailVerificationService {

    // signup এর সময় verification code send করবে
    void sendVerificationCode(String email) throws Exception;

    // user যে code দেবে সেটা verify করবে
    void verifyCode(String email, String code) throws Exception;

}