package com.framaFriend.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class InventoryRequest {
    private Long productId;
    private int quantityKg;
    
}
