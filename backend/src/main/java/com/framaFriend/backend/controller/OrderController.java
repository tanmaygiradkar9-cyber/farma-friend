package com.framaFriend.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.framaFriend.backend.dto.CheckoutRequest;
import com.framaFriend.backend.dto.CheckoutResponse;
import com.framaFriend.backend.dto.OrderResponse;
import com.framaFriend.backend.dto.StatusHistoryResponse;
import com.framaFriend.backend.dto.StatusUpdateRequest;
import com.framaFriend.backend.entity.OrderStatus;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

         @PostMapping
    public ResponseEntity<CheckoutResponse> place(@Valid @RequestBody CheckoutRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(user.id(), req.getAddressId()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>> myOrders(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(orderService.getByBuyer(user.id()));
    }

    @GetMapping("/farmer")
    public ResponseEntity<List<OrderResponse>> farmerOrders(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(orderService.getByFarmer(user.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(orderService.getById(id, user));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(orderService.updateStatus(id, req.getStatus(), user));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(orderService.updateStatus(id, OrderStatus.CANCELLED, user));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<StatusHistoryResponse>> history(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(orderService.getHistory(id, user));
    }


}