package com.framaFriend.backend.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.framaFriend.backend.entity.PreBookingStatus;
import com.framaFriend.backend.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findByActiveTrue();
    List<Product> findByFarmerId(Long farmerId);


        // Products past their last sellable day, skipping any that still have open pre-bookings
    @Query("select p from Product p where p.active = true and p.expiresOn is not null "
            + "and p.expiresOn < :asOf "
            + "and not exists (select b.id from PreBooking b where b.product = p and b.status = :status)")
    List<Product> findExpiredWithoutOpenBookings(@Param("asOf") LocalDate asOf,
            @Param("status") PreBookingStatus status);
    
}
