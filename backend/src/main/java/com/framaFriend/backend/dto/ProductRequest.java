package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.framaFriend.backend.entity.Category;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ProductRequest {

    @NotBlank 
    @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String description;
    @NotNull 
    private Category category;
    @NotNull 
    @DecimalMin("0.01")
    private BigDecimal pricePerKg;
    private  LocalDate harvestDate;

    @Min(1)
    @Max(365)
    private Integer shelfLifeDays;
    

}
