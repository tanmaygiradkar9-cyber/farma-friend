package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.framaFriend.backend.entity.Category;

public record ProductResponse(
        Long id,
        String name,
        String description,
        Category category,
        BigDecimal pricePerKg,
        LocalDate harvestDate,
        boolean preBooking,
        Long farmerId,
        String farmerName,
        Integer shelfLifeDays,
        LocalDate expiresOn,
        String farmerCity,
        String farmerState,
        String imageUrl) {

}