package com.framaFriend.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.entity.PreBookingStatus;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.repository.PreBookingRepository;
import com.framaFriend.backend.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaintenanceJobService {

    private final PreBookingRepository preBookingRepository;
    private final PreBookingService preBookingService;
    private final ProductRepository productRepository;

    // Not @Transactional on purpose: every booking is converted in its own transaction,
    // so one failure does not undo the others
    public int convertDuePreBookings(LocalDate asOf) {
        List<Long> ids = preBookingRepository.findIdsReadyToConvert(PreBookingStatus.BOOKED, asOf);

        int converted = 0;
        for (Long id : ids) {
            try {
                preBookingService.autoConvert(id);
                converted++;
            } catch (Exception e) {
                log.error("Could not convert pre-booking {}", id, e);
            }
        }
        log.info("Pre-booking conversion as of {}: {} of {} converted", asOf, converted, ids.size());
        return converted;
    }

    @Transactional
    public int expireProducts(LocalDate asOf) {
        List<Product> expired = productRepository
                .findExpiredWithoutOpenBookings(asOf, PreBookingStatus.BOOKED);
        expired.forEach(product -> product.setActive(false));

        log.info("Product expiry as of {}: {} products taken off sale", asOf, expired.size());
        return expired.size();
    }
}