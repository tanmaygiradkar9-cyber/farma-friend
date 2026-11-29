package com.framaFriend.backend.dto;

import java.time.LocalDateTime;

import com.framaFriend.backend.entity.OrderStatus;

public record StatusHistoryResponse(OrderStatus fromStatus, OrderStatus toStatus, LocalDateTime changedAt) {
    
}
