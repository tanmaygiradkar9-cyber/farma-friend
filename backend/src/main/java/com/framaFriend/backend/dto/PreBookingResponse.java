package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.framaFriend.backend.entity.PreBookingStatus;

public record PreBookingResponse(
        Long id,
        Long buyerId,
        Long productId,
        String productName,
        int quantityKg,
        BigDecimal priceAtBooking,
        LocalDate harvestDate,
        PreBookingStatus status,
        Long orderId,
        String cancelReason) {
}