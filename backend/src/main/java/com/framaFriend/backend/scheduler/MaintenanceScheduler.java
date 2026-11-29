package com.framaFriend.backend.scheduler;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.framaFriend.backend.service.MaintenanceJobService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MaintenanceScheduler {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final MaintenanceJobService jobs;

    // Runs first, so bookings become orders before any product is considered expired
    @Scheduled(cron = "${app.scheduler.convert-cron:0 5 0 * * *}", zone = "Asia/Kolkata")
    public void convertDuePreBookings() {
        jobs.convertDuePreBookings(LocalDate.now(IST));
    }

    @Scheduled(cron = "${app.scheduler.expire-cron:0 15 0 * * *}", zone = "Asia/Kolkata")
    public void expireProducts() {
        jobs.expireProducts(LocalDate.now(IST));
    }
}
