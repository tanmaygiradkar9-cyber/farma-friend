package com.framaFriend.backend.dto;

import java.time.LocalDate;

public record ProductDemand(Long productId, String productName, LocalDate harvestDate,
        Long bookedKg, Long bookings) {
    
}
