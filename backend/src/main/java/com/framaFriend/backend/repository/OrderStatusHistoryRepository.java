package com.framaFriend.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.framaFriend.backend.entity.OrderStatusHistory;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
    List<OrderStatusHistory> findByOrderIdOrderByChangedAtAsc(Long orderId);
    
}
