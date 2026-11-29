package com.framaFriend.backend.entity;


import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity 
@Table (name="users")
@Getter 
@Setter 
@NoArgsConstructor 
public class User {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private  Long id;

    private  String name;
    @Column(unique = true,nullable = false) 
    private String email;


    @Column(nullable = false)
    private String password;


    @Enumerated(EnumType.STRING)
    private  Role role; 
    private  LocalDateTime createdAt=LocalDateTime.now();


        // Optional contact and location details
    private String phone;
    private String city;
    private String state;

    // Tokens issued before this moment are rejected (set when the password changes)
    private LocalDateTime passwordChangedAt;
    
} 
