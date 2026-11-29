package com.framaFriend.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.MandiPriceRequest;
import com.framaFriend.backend.dto.MandiPriceResponse;
import com.framaFriend.backend.entity.MandiPrice;
import com.framaFriend.backend.repository.MandiPriceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MandiPriceService {

    private final MandiPriceRepository mandiPriceRepository;

    // Only admins reach this method: SecurityConfig restricts POST /api/mandi-prices to ADMIN
    @Transactional
    public MandiPriceResponse create(MandiPriceRequest req) {
        String crop = req.getCropName().trim();
        String mandi = req.getMandiName().trim();

        if (mandiPriceRepository.existsByCropNameIgnoreCaseAndMandiNameIgnoreCaseAndPriceDate(
                crop, mandi, req.getPriceDate())) {
            throw new IllegalArgumentException("Price already exists for this crop, mandi and date");
        }

        MandiPrice price = new MandiPrice();
        price.setCropName(crop);
        price.setMandiName(mandi);
        price.setPricePerKg(req.getPricePerKg());
        price.setPriceDate(req.getPriceDate());

        return toResponse(mandiPriceRepository.save(price));
    }

    @Transactional(readOnly = true)
    public List<MandiPriceResponse> getByCrop(String crop) {
        return mandiPriceRepository.findByCropNameIgnoreCaseOrderByPriceDateDescIdDesc(crop.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private MandiPriceResponse toResponse(MandiPrice p) {
        return new MandiPriceResponse(p.getId(), p.getCropName(), p.getMandiName(),
                p.getPricePerKg(), p.getPriceDate());
    }
}