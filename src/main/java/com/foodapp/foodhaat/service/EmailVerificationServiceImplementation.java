package com.foodapp.foodhaat.service;

import java.util.Calendar;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.foodapp.foodhaat.model.EmailVerificationToken;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.EmailVerificationTokenRepository;
import com.foodapp.foodhaat.repository.UserRepository;

@Service
public class EmailVerificationServiceImplementation implements EmailVerificationService {

    @Autowired
    private EmailVerificationTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Override
    public void sendVerificationCode(String email) throws Exception {

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new Exception("User not found with email " + email);
        }

        User user = optionalUser.get();

        String code = String.format("%06d", new Random().nextInt(999999));

        EmailVerificationToken token = new EmailVerificationToken();
        token.setEmail(email);
        token.setCode(code);
        token.setUser(user);
        token.setUsed(false);
        token.setType("REGISTER");

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 10);
        token.setExpiryTime(calendar.getTime());

        tokenRepository.save(token);

        emailService.sendVerificationEmail(email, code);
    }

    @Override
    public void verifyCode(String email, String code) throws Exception {

        Optional<EmailVerificationToken> optionalToken =
                tokenRepository.findByEmailAndCodeAndType(email, code, "REGISTER");

        if (optionalToken.isEmpty()) {
            throw new Exception("Invalid verification code");
        }

        EmailVerificationToken token = optionalToken.get();

        if (token.isUsed()) {
            throw new Exception("Verification code already used");
        }

        if (token.getExpiryTime().before(Calendar.getInstance().getTime())) {
            throw new Exception("Verification code has expired");
        }

        User user = token.getUser();
        user.setEnabled(true);
        user.setEmailVerified(true);
        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);
    }
}