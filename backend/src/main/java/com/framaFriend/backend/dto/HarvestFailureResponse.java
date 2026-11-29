package com.framaFriend.backend.dto;

public record HarvestFailureResponse(
        Long productId,
        String productName,
        int cancelledBookings,
        int affectedKg) {
}
