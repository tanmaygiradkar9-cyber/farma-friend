package com.framaFriend.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.framaFriend.backend.dto.CartItemRequest;
import com.framaFriend.backend.dto.CartResponse;
import com.framaFriend.backend.dto.StockChangeRequest;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.CartService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> get(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(cartService.getCart(user.id()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> add(@Valid @RequestBody CartItemRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(cartService.addItem(user.id(), req));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> update(@PathVariable Long productId,
            @Valid @RequestBody StockChangeRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(cartService.updateQuantity(user.id(), productId, req.getQuantityKg()));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> remove(@PathVariable Long productId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(cartService.removeItem(user.id(), productId));
    }

    @DeleteMapping
    public ResponseEntity<CartResponse> clear(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(cartService.clear(user.id()));
    }
}