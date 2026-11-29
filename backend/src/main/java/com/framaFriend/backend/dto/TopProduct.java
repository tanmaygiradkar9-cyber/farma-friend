package com.framaFriend.backend.dto;

import java.math.BigDecimal;

public record TopProduct(Long productId, String productName, Long soldKg, BigDecimal revenue) {
    
}
