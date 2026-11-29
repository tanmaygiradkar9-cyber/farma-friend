package com.framaFriend.backend.dto;

import java.math.BigDecimal;

public record OrderItemResponse(Long productId,
        String productName,
        int quantityKg,
        BigDecimal priceAtPurchase,
        BigDecimal lineTotal) {
    
}
