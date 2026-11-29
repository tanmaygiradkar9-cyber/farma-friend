package com.framaFriend.backend.controller;

import java.util.NoSuchElementException;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;

import com.framaFriend.backend.dto.ProductResponse;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.ProductImageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageService imageService;

    @PutMapping(value = "/products/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> upload(@PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(imageService.upload(id, file, user));
    }

    @DeleteMapping("/products/{id}/image")
    public ResponseEntity<ProductResponse> remove(@PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(imageService.remove(id, user));
    }

    // Public. The file name is random and never reused, so browsers may cache it for a year.
    @GetMapping("/images/{filename}")
    public ResponseEntity<byte[]> get(@PathVariable String filename) {
        byte[] data = imageService.load(filename)
                .orElseThrow(() -> new NoSuchElementException("Image not found"));

        MediaType type = filename.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(type)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic())
                .body(data);
    }
}
