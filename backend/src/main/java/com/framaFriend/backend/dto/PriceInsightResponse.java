package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceInsightResponse(Long productId,
        String productName,
        BigDecimal yourPricePerKg,
        BigDecimal mandiPricePerKg,
        String mandiName,
        LocalDate priceDate,
        BigDecimal differencePercent,
        PriceVerdict verdict,
        boolean stale,
        String message) {
    
}
