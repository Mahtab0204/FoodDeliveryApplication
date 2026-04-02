package com.foodapp.foodhaat.controller;

import com.foodapp.foodhaat.domain.USER_ROLE;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.config.JwtProvider;
import com.foodapp.foodhaat.model.Cart;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.repository.CartRepository;
import com.foodapp.foodhaat.repository.UserRepository;
import com.foodapp.foodhaat.request.LoginRequest;
import com.foodapp.foodhaat.request.ResetPasswordRequest;
import com.foodapp.foodhaat.response.ApiResponse;
import com.foodapp.foodhaat.response.AuthResponse;
import com.foodapp.foodhaat.service.CustomeUserServiceImplementation;
import com.foodapp.foodhaat.service.EmailVerificationService;
import com.foodapp.foodhaat.service.UserService;

import jakarta.validation.Valid;

import java.util.Collection;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @GetMapping("/hello-world")
    public String helloWorld() {
        return "Hello World";
    }

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final CustomeUserServiceImplementation customUserDetails;
    private final CartRepository cartRepository;
    private final UserService userService;
    private final EmailVerificationService emailVerificationService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            CustomeUserServiceImplementation customUserDetails,
            CartRepository cartRepository,
            UserService userService,
            EmailVerificationService emailVerificationService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.customUserDetails = customUserDetails;
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> createUserHandler(@Valid @RequestBody User user) throws Exception {

        String email = user.getEmail();
        String password = user.getPassword();
        String fullName = user.getFullName();
        USER_ROLE role = user.getRole();

        Optional<User> isEmailExist = userRepository.findByEmail(email);

        if (isEmailExist.isPresent()) {
            throw new UserException("Email is already used with another account");
        }

        if (role == null) {
            role = USER_ROLE.ROLE_CUSTOMER;
        }

        if (role == USER_ROLE.ROLE_SUPER_ADMIN || role == USER_ROLE.ROLE_ADMIN) {
            throw new UserException("You are not allowed to register with this role");
        }

        User createdUser = new User();
        createdUser.setEmail(email);
        createdUser.setFullName(fullName);
        createdUser.setPassword(passwordEncoder.encode(password));
        createdUser.setRole(role);

        // verify না করা পর্যন্ত account fully active না
        createdUser.setEnabled(false);
        createdUser.setEmailVerified(false);

        User savedUser = userRepository.save(createdUser);

        Cart cart = new Cart();
        cart.setCustomer(savedUser);
        cartRepository.save(cart);

        emailVerificationService.sendVerificationCode(savedUser.getEmail());

        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(null); // IMPORTANT: signup এর পর jwt দিও না
        authResponse.setMessage("Register success. Verification code sent to your email.");
        authResponse.setRole(savedUser.getRole());

        return new ResponseEntity<>(authResponse, HttpStatus.OK);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse> verifyEmail(
            @RequestParam("email") String email,
            @RequestParam("code") String code) throws Exception {

        emailVerificationService.verifyCode(email, code);

        ApiResponse res = new ApiResponse();
        res.setMessage("Email verified successfully.");
        res.setStatus(true);

        return ResponseEntity.ok(res);
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signin(@RequestBody LoginRequest loginRequest) throws UserException {

        String username = loginRequest.getEmail();
        String password = loginRequest.getPassword();

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!user.isEmailVerified() || !user.isEnabled()) {
            throw new BadCredentialsException("Please verify your email first");
        }

        Authentication authentication = authenticate(username, password);

        String token = jwtProvider.generateToken(authentication);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setMessage("Login Success");
        authResponse.setJwt(token);

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String roleName = authorities.isEmpty() ? null : authorities.iterator().next().getAuthority();

        if (roleName != null) {
            authResponse.setRole(USER_ROLE.valueOf(roleName));
        }

        return new ResponseEntity<>(authResponse, HttpStatus.OK);
    }

    private Authentication authenticate(String username, String password) {
        UserDetails userDetails = customUserDetails.loadUserByUsername(username);

        if (userDetails == null) {
            throw new BadCredentialsException("Invalid username or password");
        }

        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }

    @PostMapping("/reset-password-request")
    public ResponseEntity<ApiResponse> resetPasswordRequest(@RequestParam("email") String email) throws UserException {
        userService.sendResetPasswordCode(email);

        ApiResponse res = new ApiResponse();
        res.setMessage("Password reset verification code sent successfully.");
        res.setStatus(true);

        return ResponseEntity.ok(res);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@RequestBody ResetPasswordRequest req) throws UserException {

        userService.resetPassword(
                req.getEmail(),
                req.getCode(),
                req.getPassword()
        );

        ApiResponse res = new ApiResponse();
        res.setMessage("Password updated successfully.");
        res.setStatus(true);

        return ResponseEntity.ok(res);
    }
}