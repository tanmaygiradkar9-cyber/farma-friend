package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MandiPriceResponse(Long id,
        String cropName,
        String mandiName,
        BigDecimal pricePerKg,
        LocalDate priceDate) {
    
}
