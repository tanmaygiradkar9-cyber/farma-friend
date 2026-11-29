package com.framaFriend.backend.dto;

import java.time.LocalDateTime;

public record NotificationResponse(Long id, String type, String message, Long orderId,
        boolean seen, LocalDateTime createdAt) {
    
}
