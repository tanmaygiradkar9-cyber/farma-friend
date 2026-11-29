package com.framaFriend.backend.dto;

import com.framaFriend.backend.entity.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        String phone,
        String city,
        String state) {
}