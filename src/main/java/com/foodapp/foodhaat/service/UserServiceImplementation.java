package com.foodapp.foodhaat.service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.config.JwtProvider;
import com.foodapp.foodhaat.domain.USER_ROLE;
import com.foodapp.foodhaat.model.EmailVerificationToken;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.EmailVerificationTokenRepository;
import com.foodapp.foodhaat.repository.UserRepository;

@Service
public class UserServiceImplementation implements UserService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public UserServiceImplementation(
            UserRepository userRepository,
            JwtProvider jwtProvider,
            PasswordEncoder passwordEncoder,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            JavaMailSender javaMailSender) {

        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.javaMailSender = javaMailSender;
    }

    @Override
    public User findUserProfileByJwt(String jwt) throws UserException {
        String email = jwtProvider.getEmailFromJwtToken(jwt);

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new UserException("User does not exist with email " + email);
        }

        return optionalUser.get();
    }

    @Override
    public User findUserByEmail(String email) throws UserException {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            return optionalUser.get();
        }

        throw new UserException("User does not exist with email " + email);
    }

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> findUsersByRole(USER_ROLE role) {
        return userRepository.findByRole(role);
    }

    @Override
    public List<User> getAllCustomers() {
        return userRepository.findByRole(USER_ROLE.ROLE_CUSTOMER);
    }

    @Override
    public List<User> getAllRestaurantOwners() {
        return userRepository.findByRole(USER_ROLE.ROLE_RESTAURANT_OWNER);
    }

    @Override
    public List<User> getPendingRestaurantOwners() {
        return userRepository.getPendingRestaurantOwners();
    }

    @Override
    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public void sendPasswordResetEmail(User user) throws UserException {
        sendResetPasswordCode(user.getEmail());
    }

    @Override
    public void sendResetPasswordCode(String email) throws UserException {
        User user = findUserByEmail(email);

        String code = generateVerificationCode();
        Date expiryDate = calculateExpiryDate();

        EmailVerificationToken token = new EmailVerificationToken();
        token.setEmail(email);
        token.setCode(code);
        token.setUser(user);
        token.setExpiryTime(expiryDate);
        token.setUsed(false);
        token.setType("RESET_PASSWORD");

        emailVerificationTokenRepository.save(token);

        sendEmail(
                email,
                "Password Reset Verification Code",
                "Your password reset code is: " + code + "\nThis code will expire in 10 minutes."
        );
    }

    @Override
    public void resetPassword(String email, String code, String newPassword) throws UserException {
        EmailVerificationToken token = emailVerificationTokenRepository
                .findByEmailAndCodeAndType(email, code, "RESET_PASSWORD")
                .orElseThrow(() -> new UserException("Invalid verification code"));

        if (token.isUsed()) {
            throw new UserException("Verification code already used");
        }

        if (token.getExpiryTime().before(new Date())) {
            throw new UserException("Verification code has expired");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        token.setUsed(true);
        emailVerificationTokenRepository.save(token);
    }

    private void sendEmail(String to, String subject, String message) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();

        mailMessage.setFrom(fromEmail);
        mailMessage.setTo(to);
        mailMessage.setSubject(subject);
        mailMessage.setText(message);

        javaMailSender.send(mailMessage);
    }

    private String generateVerificationCode() {
        int code = (int) (Math.random() * 900000) + 100000;
        return String.valueOf(code);
    }

    private Date calculateExpiryDate() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.MINUTE, 10);
        return cal.getTime();
    }
}