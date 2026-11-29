package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.framaFriend.backend.entity.PaymentAttemptStatus;
import com.framaFriend.backend.entity.PaymentMethod;
import com.framaFriend.backend.entity.PaymentType;

public record PaymentResponse(
        Long id,
        String checkoutId,
        Long orderId,
        PaymentType type,
        PaymentAttemptStatus status,
        PaymentMethod method,
        BigDecimal amount,
        String reference,
        LocalDateTime createdAt) {
}