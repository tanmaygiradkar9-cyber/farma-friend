package com.framaFriend.backend.dto;

import java.math.BigDecimal;

public record CartItemResponse(Long productId,
        String productName,
        BigDecimal pricePerKg,
        int quantityKg,
        BigDecimal lineTotal) {
    
}
