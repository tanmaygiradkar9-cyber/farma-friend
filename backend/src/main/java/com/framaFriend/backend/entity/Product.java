package com.framaFriend.backend.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@Entity 
@Table(name = "products")
@NoArgsConstructor 
public class Product {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    private  Category category;

    @Column(nullable = false,precision = 10,scale=2)
    private BigDecimal pricePerKg;

    private  LocalDate harvestDate;

    private  boolean active=true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id")
    private User farmer;

    private LocalDateTime createdAt=LocalDateTime.now();

    private Integer shelfLifeDays;
    private LocalDate expiresOn;
    public  boolean isExpired(LocalDate today){
        return expiresOn!=null && expiresOn.isBefore(today);
    }

     // File name of the main image inside the upload folder; null when there is no image
    private String imageFile;



    
}
