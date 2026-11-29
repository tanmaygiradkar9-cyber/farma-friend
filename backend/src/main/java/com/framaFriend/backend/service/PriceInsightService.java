package com.framaFriend.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.PriceInsightResponse;
import com.framaFriend.backend.dto.PriceVerdict;
import com.framaFriend.backend.entity.MandiPrice;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.entity.Role;
import com.framaFriend.backend.exception.ForbiddenException;
import com.framaFriend.backend.repository.MandiPriceRepository;
import com.framaFriend.backend.repository.ProductRepository;
import com.framaFriend.backend.security.AuthenticatedUser;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PriceInsightService {

    private static final BigDecimal FAIR_RANGE_PERCENT = new BigDecimal("5");

    private static final int STALE_AFTER_DAYS = 7;

    private  final ProductRepository productRepository;
    private final MandiPriceRepository mandiPriceRepository;

         @Transactional(readOnly = true)
    public PriceInsightResponse getInsight(Long productId, AuthenticatedUser user) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));

        // Farmers can only see insights for their own products; admins can see all
        if (user.role() != Role.ADMIN && !product.getFarmer().getId().equals(user.id())) {
            throw new ForbiddenException("You can only view insights for your own products");
        }

        Optional<MandiPrice> reference = mandiPriceRepository
                .findFirstByCropNameIgnoreCaseOrderByPriceDateDescIdDesc(product.getName());
        // ... baaki method waisa hi rahega

        if (reference.isEmpty()) {
            return new PriceInsightResponse(product.getId(), product.getName(),
                    product.getPricePerKg(), null, null, null, null,
                    PriceVerdict.NO_REFERENCE, false,
                    "No mandi price is available for this crop yet");
        }

        MandiPrice mandi = reference.get();

        // (your price - mandi price) / mandi price * 100
        BigDecimal differencePercent = product.getPricePerKg()
                .subtract(mandi.getPricePerKg())
                .multiply(BigDecimal.valueOf(100))
                .divide(mandi.getPricePerKg(), 1, RoundingMode.HALF_UP);

        PriceVerdict verdict;
        if (differencePercent.abs().compareTo(FAIR_RANGE_PERCENT) <= 0) {
            verdict = PriceVerdict.FAIR;
        } else if (differencePercent.signum() > 0) {
            verdict = PriceVerdict.ABOVE_MARKET;
        } else {
            verdict = PriceVerdict.BELOW_MARKET;
        }

        boolean stale = mandi.getPriceDate().isBefore(LocalDate.now().minusDays(STALE_AFTER_DAYS));

        return new PriceInsightResponse(product.getId(), product.getName(),
                product.getPricePerKg(), mandi.getPricePerKg(), mandi.getMandiName(),
                mandi.getPriceDate(), differencePercent, verdict, stale,
                buildMessage(verdict, differencePercent.abs()));
    }

    private String buildMessage(PriceVerdict verdict, BigDecimal absPercent) {
        return switch (verdict) {
            case FAIR -> "Your price is close to the mandi rate";
            case ABOVE_MARKET -> "Your price is " + absPercent
                    + "% above the mandi rate. Buyers may prefer cheaper options";
            case BELOW_MARKET -> "Your price is " + absPercent
                    + "% below the mandi rate. You may be able to ask for more";
            case NO_REFERENCE -> "No mandi price is available for this crop yet";
        };
    }
    
}
