package com.framaFriend.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.framaFriend.backend.dto.MandiPriceRequest;
import com.framaFriend.backend.dto.MandiPriceResponse;
import com.framaFriend.backend.service.MandiPriceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/mandi-prices")
@RequiredArgsConstructor 
public class MandiPriceController {

    private final MandiPriceService mandiPriceService;

    @PostMapping
    public ResponseEntity<MandiPriceResponse> create(@Valid @RequestBody MandiPriceRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mandiPriceService.create(req));
    }

    @GetMapping
    public ResponseEntity<List<MandiPriceResponse>> getByCrop(@RequestParam String crop) {
        return ResponseEntity.ok(mandiPriceService.getByCrop(crop));
    }
    
}
