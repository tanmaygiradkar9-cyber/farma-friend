package com.framaFriend.backend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.framaFriend.backend.entity.MandiPrice;

public interface MandiPriceRepository extends JpaRepository<MandiPrice, Long> {
    Optional<MandiPrice> findFirstByCropNameIgnoreCaseOrderByPriceDateDescIdDesc(String cropName);

    List<MandiPrice> findByCropNameIgnoreCaseOrderByPriceDateDescIdDesc(String cropName);

    boolean existsByCropNameIgnoreCaseAndMandiNameIgnoreCaseAndPriceDate(
            String cropName, String mandiName, LocalDate priceDate);
    
}
