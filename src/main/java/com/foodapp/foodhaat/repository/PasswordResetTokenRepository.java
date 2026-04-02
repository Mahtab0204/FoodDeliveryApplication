package com.foodapp.foodhaat.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodapp.foodhaat.model.PasswordResetToken;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    PasswordResetToken findByToken(String token);
}