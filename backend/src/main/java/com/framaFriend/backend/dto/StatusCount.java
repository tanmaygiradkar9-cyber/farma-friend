package com.framaFriend.backend.dto;

import com.framaFriend.backend.entity.OrderStatus;

public record StatusCount(OrderStatus status, Long orders) {
    
}
