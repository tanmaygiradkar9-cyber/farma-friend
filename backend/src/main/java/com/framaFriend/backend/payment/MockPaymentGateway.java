package com.framaFriend.backend.payment;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.framaFriend.backend.entity.PaymentMethod;

// A fake gateway for development: it never talks to a bank and never sees card details
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public GatewayResult charge(BigDecimal amount, PaymentMethod method, boolean simulateFailure) {
        String reference = "MOCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new GatewayResult(!simulateFailure, reference);
    }
}