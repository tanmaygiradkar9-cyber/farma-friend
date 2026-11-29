package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.framaFriend.backend.entity.OrderStatus;
import com.framaFriend.backend.entity.PaymentStatus;

public record OrderResponse(
        Long id,
        Long buyerId,
        Long farmerId,
        String farmerName,
        OrderStatus status,
        PaymentStatus paymentStatus,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        String checkoutId,
        List<OrderItemResponse> items,
        ShippingAddressResponse shippingAddress) {
}