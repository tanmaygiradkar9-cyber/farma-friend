package com.framaFriend.backend.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Append-only ledger: rows are only ever added, never changed
@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payments_buyer_created", columnList = "buyer_id, created_at"),
        @Index(name = "idx_payments_checkout", columnList = "checkout_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "checkout_id", nullable = false)
    private String checkoutId;

    // Set only for refunds, which belong to one order
    private Long orderId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentAttemptStatus status;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // The gateway's transaction reference
    private String reference;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
