package com.framaFriend.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.PaymentRequest;
import com.framaFriend.backend.dto.PaymentResponse;
import com.framaFriend.backend.entity.Order;
import com.framaFriend.backend.entity.OrderStatus;
import com.framaFriend.backend.entity.Payment;
import com.framaFriend.backend.entity.PaymentAttemptStatus;
import com.framaFriend.backend.entity.PaymentStatus;
import com.framaFriend.backend.entity.PaymentType;
import com.framaFriend.backend.event.OrderEvent;
import com.framaFriend.backend.event.OrderEventType;
import com.framaFriend.backend.payment.GatewayResult;
import com.framaFriend.backend.payment.PaymentGateway;
import com.framaFriend.backend.repository.OrderRepository;
import com.framaFriend.backend.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;
    private final ApplicationEventPublisher eventPublisher;

    // Pays every unpaid, not-cancelled order of one checkout in a single charge
    @Transactional
    public PaymentResponse pay(String checkoutId, PaymentRequest req, Long buyerId) {
        // Looked up by checkout AND buyer, so someone else's checkout looks like "not found"
        List<Order> orders = orderRepository.findByCheckoutIdAndBuyerId(checkoutId, buyerId);
        if (orders.isEmpty()) {
            throw new NoSuchElementException("Checkout not found");
        }

        List<Order> payable = orders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PENDING
                        && o.getStatus() != OrderStatus.CANCELLED)
                .toList();
        if (payable.isEmpty()) {
            throw new IllegalArgumentException("Nothing to pay for this checkout");
        }

        BigDecimal amount = payable.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        GatewayResult result = paymentGateway.charge(amount, req.getMethod(), req.isSimulateFailure());

        Payment payment = new Payment();
        payment.setCheckoutId(checkoutId);
        payment.setBuyerId(buyerId);
        payment.setType(PaymentType.CHARGE);
        payment.setStatus(result.success() ? PaymentAttemptStatus.SUCCESS : PaymentAttemptStatus.FAILED);
        payment.setMethod(req.getMethod());
        payment.setAmount(amount);
        payment.setReference(result.reference());
        // A failed attempt is saved too: the ledger keeps the full history
        paymentRepository.save(payment);

        if (result.success()) {
            for (Order order : payable) {
                order.setPaymentStatus(PaymentStatus.PAID);
                eventPublisher.publishEvent(OrderEvent.from(OrderEventType.ORDER_PAID, order));
            }
        }
        return toResponse(payment);
    }

    // Called when an order is cancelled: a paid order gets its money back
    @Transactional
    public void refundIfPaid(Order order) {
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            return;
        }

        Payment refund = new Payment();
        refund.setCheckoutId(order.getCheckoutId());
        refund.setOrderId(order.getId());
        refund.setBuyerId(order.getBuyer().getId());
        refund.setType(PaymentType.REFUND);
        refund.setStatus(PaymentAttemptStatus.SUCCESS);
        refund.setAmount(order.getTotalAmount());
        refund.setReference("MOCK-REFUND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        paymentRepository.save(refund);

        order.setPaymentStatus(PaymentStatus.REFUNDED);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> myPayments(Long buyerId) {
        return paymentRepository.findTop50ByBuyerIdOrderByCreatedAtDesc(buyerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getCheckoutId(), p.getOrderId(), p.getType(),
                p.getStatus(), p.getMethod(), p.getAmount(), p.getReference(), p.getCreatedAt());
    }
}
