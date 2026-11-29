package com.framaFriend.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;


import com.framaFriend.backend.entity.Order;

public interface OrderRepository extends JpaRepository<Order,Long> {
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<Order> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);

        List<Order> findByCheckoutIdAndBuyerId(String checkoutId, Long buyerId);
    
    
}
