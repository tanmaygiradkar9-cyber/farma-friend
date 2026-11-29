package com.framaFriend.backend.security;

import com.framaFriend.backend.entity.Role;

public record AuthenticatedUser(Long id, String email, Role role) {
    
}
