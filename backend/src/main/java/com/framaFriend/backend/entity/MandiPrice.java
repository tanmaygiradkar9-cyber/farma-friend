package com.framaFriend.backend.entity;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@Table(name = "mandi_prices", uniqueConstraints = @UniqueConstraint(
        columnNames = { "crop_name", "mandi_name", "price_date" }))
@Getter
@Setter
@NoArgsConstructor
public class MandiPrice {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "crop_name", nullable = false)
    private String cropName;

    @Column(name = "mandi_name", nullable = false)
    private String mandiName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerKg;

    @Column(name = "price_date", nullable = false)
    private LocalDate priceDate;

    private LocalDateTime createdAt = LocalDateTime.now();
    
}
