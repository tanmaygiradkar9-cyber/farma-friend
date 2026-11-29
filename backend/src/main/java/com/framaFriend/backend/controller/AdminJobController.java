package com.framaFriend.backend.controller;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.framaFriend.backend.service.MaintenanceJobService;

import lombok.RequiredArgsConstructor;

// Admin-only manual triggers for the nightly jobs; "asOf" lets an admin run them for another date
@RestController
@RequestMapping("/api/admin/jobs")
@RequiredArgsConstructor
public class AdminJobController {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final MaintenanceJobService jobs;

    public record JobResult(String job, LocalDate asOf, int processed) {
    }

    @PostMapping("/convert-prebookings")
    public ResponseEntity<JobResult> convert(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOf) {
        LocalDate date = asOf != null ? asOf : LocalDate.now(IST);
        return ResponseEntity.ok(new JobResult("convert-prebookings", date, jobs.convertDuePreBookings(date)));
    }

    @PostMapping("/expire-products")
    public ResponseEntity<JobResult> expire(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOf) {
        LocalDate date = asOf != null ? asOf : LocalDate.now(IST);
        return ResponseEntity.ok(new JobResult("expire-products", date, jobs.expireProducts(date)));
    }
}
