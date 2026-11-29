package com.framaFriend.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.framaFriend.backend.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findTop50ByBuyerIdOrderByCreatedAtDesc(Long buyerId);
}
