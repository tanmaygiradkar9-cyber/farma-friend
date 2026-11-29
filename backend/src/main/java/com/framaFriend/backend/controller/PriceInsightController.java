package com.framaFriend.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.framaFriend.backend.dto.PriceInsightResponse;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.PriceInsightService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/products")
@RequiredArgsConstructor 
public class PriceInsightController {

    private  final PriceInsightService priceInsightService;


        @GetMapping("/{id}/price-insight")
    public ResponseEntity<PriceInsightResponse> getInsight(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(priceInsightService.getInsight(id, user));
    }
    
}
