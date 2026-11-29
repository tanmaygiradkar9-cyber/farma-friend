package com.framaFriend.backend.payment;

import java.math.BigDecimal;

import com.framaFriend.backend.entity.PaymentMethod;

// The rest of the app only knows this interface, so a real gateway can replace the mock later
public interface PaymentGateway {

    GatewayResult charge(BigDecimal amount, PaymentMethod method, boolean simulateFailure);
}
