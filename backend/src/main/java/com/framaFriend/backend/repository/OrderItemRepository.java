package com.framaFriend.backend.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.framaFriend.backend.dto.StatusAmount;
import com.framaFriend.backend.dto.StatusCount;
import com.framaFriend.backend.dto.TopProduct;
import com.framaFriend.backend.entity.OrderItem;
import com.framaFriend.backend.entity.OrderStatus;

public interface OrderItemRepository extends JpaRepository<OrderItem,Long> {

    // Money per order status, counting only this farmer's items
    @Query("select new com.framaFriend.backend.dto.StatusAmount(o.status, sum(i.priceAtPurchase * i.quantityKg)) "
            + "from OrderItem i join i.order o "
            + "where i.product.farmer.id = :farmerId group by o.status")
    List<StatusAmount> sumAmountByStatus(@Param("farmerId") Long farmerId);


     @Query("select new com.framaFriend.backend.dto.StatusCount(o.status, count(distinct o.id)) "
            + "from OrderItem i join i.order o "
            + "where i.product.farmer.id = :farmerId group by o.status")
    List<StatusCount> countOrdersByStatus(@Param("farmerId") Long farmerId);

     @Query("select new com.framaFriend.backend.dto.TopProduct(p.id, p.name, sum(i.quantityKg), "
            + "sum(i.priceAtPurchase * i.quantityKg)) "
            + "from OrderItem i join i.product p join i.order o "
            + "where p.farmer.id = :farmerId and o.status <> :excluded "
            + "group by p.id, p.name "
            + "order by sum(i.priceAtPurchase * i.quantityKg) desc")
    List<TopProduct> findTopProducts(@Param("farmerId") Long farmerId,
            @Param("excluded") OrderStatus excluded, Pageable pageable);
    
}
