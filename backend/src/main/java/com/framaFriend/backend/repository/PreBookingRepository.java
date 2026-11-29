package com.framaFriend.backend.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.framaFriend.backend.dto.ProductDemand;
import com.framaFriend.backend.entity.PreBooking;
import com.framaFriend.backend.entity.PreBookingStatus;

public interface PreBookingRepository extends  JpaRepository<PreBooking,Long>{
    List<PreBooking> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<PreBooking> findByProductIdOrderByCreatedAtDesc(Long productId);

    long countByProductIdAndStatus(Long productId, PreBookingStatus status);

    // coalesce: returns 0 instead of null when there are no bookings
    @Query("select coalesce(sum(p.quantityKg), 0) from PreBooking p "
            + "where p.product.id = :productId and p.status = :status")
    Long sumQuantityByProductAndStatus(@Param("productId") Long productId,
            @Param("status") PreBookingStatus status);

                List<PreBooking> findByProductIdAndStatus(Long productId, PreBookingStatus status);

        // Open demand per product for one farmer, soonest harvest first
        @Query("select new com.framaFriend.backend.dto.ProductDemand(p.id, p.name, p.harvestDate, "
        + "sum(b.quantityKg), count(b)) "
        + "from PreBooking b join b.product p "
        + "where p.farmer.id = :farmerId and b.status = :status "
            + "group by p.id, p.name, p.harvestDate "
            + "order by p.harvestDate asc")
    List<ProductDemand> findDemandByFarmer(@Param("farmerId") Long farmerId,
            @Param("status") PreBookingStatus status);
            
            // Open bookings whose harvest date has arrived
    @Query("select b.id from PreBooking b where b.status = :status "
            + "and b.product.harvestDate is not null and b.product.harvestDate <= :asOf")
    List<Long> findIdsReadyToConvert(@Param("status") PreBookingStatus status,
            @Param("asOf") LocalDate asOf);
    
}
