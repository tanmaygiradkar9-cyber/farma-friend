package com.framaFriend.backend.dto;

import java.time.LocalDate;

public record DemandResponse(Long productId,
        String productName,
        LocalDate harvestDate,
        long totalBookedKg,
        long bookingCount,
        int availableKg) {
    
}
