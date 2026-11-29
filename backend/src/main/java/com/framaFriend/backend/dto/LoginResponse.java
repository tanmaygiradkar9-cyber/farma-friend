package com.framaFriend.backend.dto;

public record LoginResponse(String token, String tokenType, UserResponse user) {
    
}
