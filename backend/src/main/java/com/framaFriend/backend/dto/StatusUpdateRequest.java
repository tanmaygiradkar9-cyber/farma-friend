package com.framaFriend.backend.dto;

import com.framaFriend.backend.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class StatusUpdateRequest {
    
    @NotNull 
    private OrderStatus status;
    
}
