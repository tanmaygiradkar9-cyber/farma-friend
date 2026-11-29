package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class MandiPriceRequest {

    
     @NotBlank 
    @Size(max = 100)
    private String cropName;

    @Size(max = 100)
    private String mandiName;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal pricePerKg;

    @NotNull
    @PastOrPresent
    private LocalDate priceDate;
    
}
