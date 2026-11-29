package com.framaFriend.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.framaFriend.backend.dto.DemandResponse;
import com.framaFriend.backend.dto.HarvestFailureResponse;
import com.framaFriend.backend.dto.PreBookingRequest;
import com.framaFriend.backend.dto.PreBookingResponse;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.PreBookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/prebookings")
@RequiredArgsConstructor
public class PreBookingController {

    private final PreBookingService preBookingService;

    @PostMapping
    public ResponseEntity<PreBookingResponse> create(@Valid @RequestBody PreBookingRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(preBookingService.create(req, user.id()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<PreBookingResponse>> myBookings(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(preBookingService.getByBuyer(user.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PreBookingResponse> getById(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(preBookingService.getById(id, user));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<PreBookingResponse>> getByProduct(@PathVariable Long productId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(preBookingService.getByProduct(productId, user));
    }

    @GetMapping("/product/{productId}/demand")
    public ResponseEntity<DemandResponse> demand(@PathVariable Long productId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(preBookingService.getDemand(productId, user));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<PreBookingResponse> cancel(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(preBookingService.cancel(id, user));
    }

    @PutMapping("/{id}/convert")
    public ResponseEntity<PreBookingResponse> convert(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(preBookingService.convert(id, user));
    }

        @PutMapping("/product/{productId}/harvest-failed")
    public ResponseEntity<HarvestFailureResponse> harvestFailed(@PathVariable Long productId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(preBookingService.failHarvest(productId, user));
    }
}