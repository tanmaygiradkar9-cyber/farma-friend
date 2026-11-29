package com.framaFriend.backend.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name = "pre_bookings")
@Getter 
@Setter 
@NoArgsConstructor 
public class PreBooking {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id")
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    private int quantityKg;

    // Price lock: the rate at the time of booking, even if the farmer changes it later
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceAtBooking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PreBookingStatus status = PreBookingStatus.BOOKED;

    // Set when the booking is converted into a normal order
    private Long orderId;
    

    @Embedded 
    private  ShippingAddress shippingAddress;

    // Why a booking was cancelled: BUYER_CANCELLED or HARVEST_FAILED
    private String cancelReason;

    private LocalDateTime createdAt = LocalDateTime.now();

    // Prevents two requests (e.g. double convert or cancel) from changing the same booking
    @Version 
    private Long version;
    
}
