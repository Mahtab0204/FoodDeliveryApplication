package com.foodapp.foodhaat.service;

import com.foodapp.foodhaat.model.PasswordResetToken;

public interface PasswordResetTokenService {

	public PasswordResetToken findByToken(String token);

	public void delete(PasswordResetToken resetToken);

}
