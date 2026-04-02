package com.foodapp.foodhaat.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodapp.foodhaat.model.EmailVerificationToken;

public interface EmailVerificationTokenRepository
        extends JpaRepository<EmailVerificationToken, Long> {

    // old method (optional রাখতে পারো)
    Optional<EmailVerificationToken> findByEmailAndCode(String email, String code);

    // NEW method for register and reset password verification
    Optional<EmailVerificationToken> findByEmailAndCodeAndType(String email, String code, String type);

}