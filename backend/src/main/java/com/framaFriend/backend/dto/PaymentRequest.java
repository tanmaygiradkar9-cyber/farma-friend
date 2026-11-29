package com.framaFriend.backend.dto;

import com.framaFriend.backend.entity.PaymentMethod;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequest {

    @NotNull
    private PaymentMethod method;

    // Exists only because the gateway is a mock: lets us test the failure path
    private boolean simulateFailure;
}