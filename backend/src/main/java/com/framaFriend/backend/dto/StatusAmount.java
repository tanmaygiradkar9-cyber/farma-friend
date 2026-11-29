package com.framaFriend.backend.dto;
import java.math.BigDecimal;

import com.framaFriend.backend.entity.OrderStatus;
public record StatusAmount(OrderStatus status, BigDecimal amount) {
}
