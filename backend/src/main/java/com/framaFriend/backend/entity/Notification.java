package com.framaFriend.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "notifications",
        // The same event can never create two notifications for the same user
        uniqueConstraints = @UniqueConstraint(columnNames = { "event_id", "user_id" }),
        indexes = @Index(name = "idx_notifications_user_created", columnList = "user_id, created_at"))
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    private String type;

    private String message;

    private Long orderId;

    private boolean seen;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
}
