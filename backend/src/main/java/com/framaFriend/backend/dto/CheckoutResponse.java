package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutResponse(String checkoutId, BigDecimal grandTotal, List<OrderResponse> orders) {
}
