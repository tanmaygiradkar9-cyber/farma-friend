package com.framaFriend.backend.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.framaFriend.backend.entity.Order;
import com.framaFriend.backend.entity.User;

public record OrderEvent( String eventId,
        OrderEventType type,
        Long orderId,
        Long buyerId,
        String buyerName,
        Long farmerId,
        String farmerName,
        String status,
        BigDecimal totalAmount,
        int itemCount,
        LocalDateTime occurredAt) {


                    public static OrderEvent from(OrderEventType type, Order order) {
        User farmer = order.getFarmer();
        return new OrderEvent(UUID.randomUUID().toString(), type, order.getId(),
                order.getBuyer().getId(), order.getBuyer().getName(),
                farmer != null ? farmer.getId() : null,
                farmer != null ? farmer.getName() : null,
                order.getStatus().name(), order.getTotalAmount(),
                order.getItems().size(), LocalDateTime.now());
    }
    
}
