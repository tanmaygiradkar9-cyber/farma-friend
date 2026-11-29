package com.framaFriend.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.framaFriend.backend.dto.PaymentRequest;
import com.framaFriend.backend.dto.PaymentResponse;
import com.framaFriend.backend.entity.PaymentAttemptStatus;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/checkout/{checkoutId}/pay")
    public ResponseEntity<PaymentResponse> pay(@PathVariable String checkoutId,
            @Valid @RequestBody PaymentRequest req,
            @AuthenticationPrincipal AuthenticatedUser user) {
        PaymentResponse response = paymentService.pay(checkoutId, req, user.id());
        // 402 Payment Required when the charge failed; the failed attempt is still in the ledger
        HttpStatus status = response.status() == PaymentAttemptStatus.SUCCESS
                ? HttpStatus.OK : HttpStatus.PAYMENT_REQUIRED;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<PaymentResponse>> myPayments(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(paymentService.myPayments(user.id()));
    }
}
