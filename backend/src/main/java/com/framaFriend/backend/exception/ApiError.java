package com.framaFriend.backend.exception;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;

public record ApiError(LocalDateTime timestamp,
        int status,
        String error,
        String path,
        Map<String, String> fieldErrors,
        String errorId) {

            public static ApiError of(HttpStatus status, String message, String path) {
        return new ApiError(LocalDateTime.now(), status.value(), message, path, null, null);
    }
    
}
