package com.framaFriend.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.framaFriend.backend.dto.InventoryRequest;
import com.framaFriend.backend.dto.InventoryResponse;
import com.framaFriend.backend.dto.StockChangeRequest;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.InventoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryResponse> create(@Valid @RequestBody InventoryRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.create(req, user.id()));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryResponse> get(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getByProductId(productId));
    }

    @PutMapping("/product/{productId}/add")
    public ResponseEntity<InventoryResponse> add(@PathVariable Long productId,
            @Valid @RequestBody StockChangeRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(inventoryService.addStockAsOwner(productId, req.getQuantityKg(), user.id()));
    }

    // Admin-only (see SecurityConfig): direct stock reduction
    @PutMapping("/product/{productId}/reduce")
    public ResponseEntity<InventoryResponse> reduce(@PathVariable Long productId,
            @Valid @RequestBody StockChangeRequest req) {
        return ResponseEntity.ok(inventoryService.reduceStock(productId, req.getQuantityKg()));
    }
}