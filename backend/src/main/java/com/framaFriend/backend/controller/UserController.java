package com.framaFriend.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.framaFriend.backend.entity.Role;
import com.framaFriend.backend.exception.ForbiddenException;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.dto.ChangePasswordRequest;
import com.framaFriend.backend.dto.LoginRequest;
import com.framaFriend.backend.dto.LoginResponse;
import com.framaFriend.backend.dto.ProfileUpdateRequest;
import com.framaFriend.backend.dto.RegisterRequest;
import com.framaFriend.backend.dto.UserResponse;

import com.framaFriend.backend.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

        @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.register(req, http.getRemoteAddr()));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req,
            HttpServletRequest http) {
        return ResponseEntity.ok(userService.login(req, http.getRemoteAddr()));
    }

        @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(userService.getById(user.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        if (user.role() != Role.ADMIN && !user.id().equals(id)) {
            throw new ForbiddenException("You can only view your own profile");
        }
        return ResponseEntity.ok(userService.getById(id));
    }

        @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody ProfileUpdateRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(userService.updateProfile(user.id(), req));
    }

    @PutMapping("/me/password")
    public ResponseEntity<LoginResponse> changePassword(@Valid @RequestBody ChangePasswordRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(userService.changePassword(user.id(), req));
    }
}