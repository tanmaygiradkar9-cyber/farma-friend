package com.framaFriend.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.framaFriend.backend.dto.FarmerDashboardResponse;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.FarmerDashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final FarmerDashboardService dashboardService;

    @GetMapping("/farmer")
    public ResponseEntity<FarmerDashboardResponse> farmer(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(dashboardService.getDashboard(user.id()));
    }
}