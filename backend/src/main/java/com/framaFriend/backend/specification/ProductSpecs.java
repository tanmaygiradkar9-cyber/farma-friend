package com.framaFriend.backend.specification;



import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.framaFriend.backend.entity.Category;
import com.framaFriend.backend.entity.Product;

import jakarta.persistence.criteria.Predicate;

public final class ProductSpecs {

    private ProductSpecs() {
    }

    // Builds the WHERE clause from only the filters the caller actually sent
    public static Specification<Product> filter(String search, Category category,
            BigDecimal minPrice, BigDecimal maxPrice, Boolean preBooking, LocalDate today) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Soft-deleted products never show up
            predicates.add(cb.isTrue(root.<Boolean>get("active")));

                        // Expired produce is hidden even before the nightly job deactivates it
            predicates.add(cb.or(
                    cb.isNull(root.get("expiresOn")),
                    cb.greaterThanOrEqualTo(root.<LocalDate>get("expiresOn"), today)));

            if (search != null && !search.isBlank()) {
                predicates.add(cb.like(cb.lower(root.<String>get("name")),
                        "%" + search.trim().toLowerCase() + "%"));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<BigDecimal>get("pricePerKg"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<BigDecimal>get("pricePerKg"), maxPrice));
            }
            if (preBooking != null) {
                if (preBooking) {
                    // Harvest still in the future: open for pre-booking
                    predicates.add(cb.greaterThan(root.<LocalDate>get("harvestDate"), today));
                } else {
                    // Ready now: no harvest date, or the date has arrived
                    predicates.add(cb.or(
                            cb.isNull(root.get("harvestDate")),
                            cb.lessThanOrEqualTo(root.<LocalDate>get("harvestDate"), today)));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}