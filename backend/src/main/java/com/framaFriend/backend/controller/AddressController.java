package com.framaFriend.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.framaFriend.backend.dto.AddressRequest;
import com.framaFriend.backend.dto.AddressResponse;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.AddressService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressResponse>> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(addressService.list(user.id()));
    }

    @PostMapping
    public ResponseEntity<AddressResponse> create(@Valid @RequestBody AddressRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.create(req, user.id()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> update(@PathVariable Long id,
            @Valid @RequestBody AddressRequest req, @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(addressService.update(id, req, user.id()));
    }

    @PutMapping("/{id}/default")
    public ResponseEntity<AddressResponse> makeDefault(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(addressService.makeDefault(id, user.id()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        addressService.delete(id, user.id());
        return ResponseEntity.noContent().build();
    }
}
