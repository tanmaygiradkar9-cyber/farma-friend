package com.framaFriend.backend.service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.ChangePasswordRequest;
import com.framaFriend.backend.dto.LoginRequest;
import com.framaFriend.backend.dto.LoginResponse;
import com.framaFriend.backend.dto.ProfileUpdateRequest;
import com.framaFriend.backend.dto.RegisterRequest;
import com.framaFriend.backend.dto.UserResponse;
import com.framaFriend.backend.entity.Role;
import com.framaFriend.backend.entity.User;
import com.framaFriend.backend.exception.ForbiddenException;
import com.framaFriend.backend.exception.InvalidCredentialsException;
import com.framaFriend.backend.ratelimit.AuthRateLimiter;
import com.framaFriend.backend.repository.UserRepository;
import com.framaFriend.backend.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthRateLimiter authRateLimiter;

       public UserResponse register(RegisterRequest req, String clientIp) {
        authRateLimiter.beforeRegister(clientIp);

        // Admin accounts are never created through the public sign-up
        if (req.getRole() == Role.ADMIN) {
            throw new ForbiddenException("Admin accounts cannot be created through registration");
        }

        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        // Only the BCrypt hash is stored, never the plain password
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(req.getRole());

        try {
            return toResponse(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            // Two sign-ups with the same email can both pass the check above at the same moment;
            // the database constraint stops the second one
            throw new IllegalArgumentException("Email already registered");
        }
    }

    public LoginResponse login(LoginRequest req, String clientIp) {
        // Refuses blocked callers before any password is checked
        authRateLimiter.beforeLogin(clientIp, req.getEmail());

        // Same message for unknown email and wrong password, so emails cannot be probed
        User user = userRepository.findByEmail(req.getEmail()).orElse(null);

        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            // Both failures are counted the same way
            authRateLimiter.loginFailed(clientIp, req.getEmail());
            throw new InvalidCredentialsException("Invalid email or password");
        }

        authRateLimiter.loginSucceeded(clientIp, req.getEmail());
        return new LoginResponse(jwtService.generateToken(user), "Bearer", toResponse(user));
    }

    public UserResponse getById(Long id) {
        return userRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    // Email and role are deliberately not editable here
    @Transactional
    public UserResponse updateProfile(Long userId, ProfileUpdateRequest req) {
        User user = findUser(userId);
        user.setName(req.getName().trim());
        user.setPhone(req.getPhone());
        user.setCity(req.getCity() == null ? null : req.getCity().trim());
        user.setState(req.getState() == null ? null : req.getState().trim());
        // No save() needed: Hibernate writes the changes when the transaction commits
        return toResponse(user);
    }

        @Transactional
    public LoginResponse changePassword(Long userId, ChangePasswordRequest req) {
        authRateLimiter.beforePasswordChange(userId);
        User user = findUser(userId);

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            authRateLimiter.passwordChangeFailed(userId);
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (passwordEncoder.matches(req.getNewPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        authRateLimiter.passwordChangeSucceeded(userId);

        return new LoginResponse(jwtService.generateToken(user), "Bearer", toResponse(user));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(),
                u.getPhone(), u.getCity(), u.getState());
    }
}