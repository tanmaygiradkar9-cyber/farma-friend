package com.framaFriend.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.framaFriend.backend.dto.CountResponse;
import com.framaFriend.backend.dto.NotificationResponse;
import com.framaFriend.backend.dto.PageResponse;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/notifications")
@RequiredArgsConstructor 
public class NotificationController {

        private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<PageResponse<NotificationResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(notificationService.list(user.id(), page, size));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<CountResponse> unreadCount(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(new CountResponse(notificationService.unreadCount(user.id())));
    }

    @PutMapping("/{id}/seen")
    public ResponseEntity<Void> markSeen(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        notificationService.markSeen(id, user.id());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/seen-all")
    public ResponseEntity<CountResponse> markAllSeen(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(new CountResponse(notificationService.markAllSeen(user.id())));
    }
    
}
