package com.framaFriend.backend.dto;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class StockChangeRequest {
    @Min(1)
    private  int quantityKg;
    
}
