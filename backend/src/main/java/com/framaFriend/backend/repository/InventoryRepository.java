package com.framaFriend.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.framaFriend.backend.dto.LowStockItem;
import com.framaFriend.backend.entity.Inventory;

public interface InventoryRepository extends  JpaRepository<Inventory, Long>{
    Optional<Inventory>findByProductId(Long productId);
    boolean existsByProductId(Long productId);

        @Query("select new com.framaFriend.backend.dto.LowStockItem(p.id, p.name, i.quantityKg) "
            + "from Inventory i join i.product p "
            + "where p.farmer.id = :farmerId and p.active = true and i.quantityKg <= :threshold "
            + "order by i.quantityKg asc")
    List<LowStockItem> findLowStock(@Param("farmerId") Long farmerId, @Param("threshold") int threshold);

    
}
