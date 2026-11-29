package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.util.List;


public record CartResponse(Long buyerId, List<CartItemResponse> items, BigDecimal totalAmount) {
    
}
