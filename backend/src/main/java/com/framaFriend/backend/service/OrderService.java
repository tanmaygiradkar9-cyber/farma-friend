package com.framaFriend.backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import com.framaFriend.backend.entity.PaymentStatus;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.CheckoutResponse;
import com.framaFriend.backend.dto.OrderItemResponse;
import com.framaFriend.backend.dto.OrderResponse;
import com.framaFriend.backend.dto.ShippingAddressResponse;
import com.framaFriend.backend.dto.StatusHistoryResponse;
import com.framaFriend.backend.entity.Address;
import com.framaFriend.backend.entity.Cart;
import com.framaFriend.backend.entity.CartItem;
import com.framaFriend.backend.entity.Order;
import com.framaFriend.backend.entity.OrderItem;
import com.framaFriend.backend.entity.OrderStatus;
import com.framaFriend.backend.entity.OrderStatusHistory;
import com.framaFriend.backend.entity.PaymentStatus;
import com.framaFriend.backend.entity.PreBooking;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.entity.Role;
import com.framaFriend.backend.entity.ShippingAddress;
import com.framaFriend.backend.entity.User;
import com.framaFriend.backend.event.OrderEvent;
import com.framaFriend.backend.event.OrderEventType;
import com.framaFriend.backend.exception.ForbiddenException;
import com.framaFriend.backend.repository.AddressRepository;
import com.framaFriend.backend.repository.CartRepository;
import com.framaFriend.backend.repository.OrderRepository;
import com.framaFriend.backend.repository.OrderStatusHistoryRepository;
import com.framaFriend.backend.security.AuthenticatedUser;

import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final InventoryService inventoryService;
    private final OrderStatusHistoryRepository historyRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final PaymentService paymentService;
    private final AddressRepository addressRepository;

    // One transaction for the whole checkout: if any item fails, nothing is saved
    // and no stock is lost
    @Transactional
    public CheckoutResponse placeOrder(Long buyerId, Long addressId) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseThrow(() -> new IllegalArgumentException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        // The address must belong to this buyer
        Address address = addressRepository.findByIdAndUserId(addressId, buyerId)
                .orElseThrow(() -> new NoSuchElementException("Address not found"));
        // ... baaki waisa hi

        // One order per farmer, so every farmer manages only their own part
        Map<Long, List<CartItem>> itemsByFarmer = cart.getItems().stream()
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getFarmer().getId(),
                        LinkedHashMap::new,
                        Collectors.toList()));

        String checkoutId = UUID.randomUUID().toString();
        LocalDate today = LocalDate.now();
        List<OrderResponse> created = new ArrayList<>();
        BigDecimal grandTotal = BigDecimal.ZERO;

        for (List<CartItem> farmerItems : itemsByFarmer.values()) {
            Order order = new Order();
            order.setBuyer(cart.getBuyer());
            order.setFarmer(farmerItems.get(0).getProduct().getFarmer());
            order.setCheckoutId(checkoutId);
            order.setShippingAddress(ShippingAddress.from(address));

            BigDecimal total = BigDecimal.ZERO;
            for (CartItem cartItem : farmerItems) {
                Product product = cartItem.getProduct();

                if (!product.isActive() || product.isExpired(today)) {
                    throw new IllegalArgumentException(product.getName() + " is no longer available");
                }

                // Throws "Insufficient stock" if not enough, which rolls back the whole
                // checkout
                inventoryService.reduceStock(product.getId(), cartItem.getQuantityKg());

                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProduct(product);
                orderItem.setQuantityKg(cartItem.getQuantityKg());
                orderItem.setPriceAtPurchase(product.getPricePerKg());
                order.getItems().add(orderItem);

                total = total.add(product.getPricePerKg()
                        .multiply(BigDecimal.valueOf(cartItem.getQuantityKg())));
            }

            order.setTotalAmount(total);
            Order saved = orderRepository.save(order);
            recordHistory(saved, null, OrderStatus.PLACED);
            eventPublisher.publishEvent(toEvent(OrderEventType.ORDER_PLACED, saved));

            created.add(toResponse(saved));
            grandTotal = grandTotal.add(total);
        }

        cart.getItems().clear();
        return new CheckoutResponse(checkoutId, grandTotal, created);
    }

    // @Transactional
    // public OrderResponse updateStatus(Long orderId, OrderStatus next) {
    // Order order = orderRepository.findById(orderId)
    // .orElseThrow(() -> new NoSuchElementException("Order not found"));

    // OrderStatus current = order.getStatus();
    // if (!current.canMoveTo(next)) {
    // throw new IllegalArgumentException(
    // "Cannot change order from " + current + " to " + next);
    // }

    // // Cancelling gives the reserved stock back, in the same transaction
    // if (next == OrderStatus.CANCELLED) {
    // for (OrderItem item : order.getItems()) {
    // inventoryService.addStock(item.getProduct().getId(), item.getQuantityKg());
    // }
    // }

    // order.setStatus(next);
    // recordHistory(order, current, next);
    // return toResponse(order);
    // }

    // @Transactional(readOnly = true)
    // public List<StatusHistoryResponse> getHistory(Long orderId) {
    // if (!orderRepository.existsById(orderId)) {
    // throw new NoSuchElementException("Order not found");
    // }
    // return historyRepository.findByOrderIdOrderByChangedAtAsc(orderId).stream()
    // .map(h -> new StatusHistoryResponse(h.getFromStatus(), h.getToStatus(),
    // h.getChangedAt()))
    // .toList();
    // }

    // @Transactional(readOnly = true)
    // public OrderResponse getById(Long id) {
    // return orderRepository.findById(id)
    // .map(this::toResponse)
    // .orElseThrow(() -> new NoSuchElementException("Order not found"));
    // }

    @Transactional(readOnly = true)
    public List<OrderResponse> getByBuyer(Long buyerId) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private void recordHistory(Order order, OrderStatus from, OrderStatus to) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(from);
        history.setToStatus(to);
        historyRepository.save(history);
    }

      private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getQuantityKg(),
                        i.getPriceAtPurchase(),
                        i.getPriceAtPurchase().multiply(BigDecimal.valueOf(i.getQuantityKg()))))
                .toList();

        User farmer = order.getFarmer();
        return new OrderResponse(
                order.getId(),
                order.getBuyer().getId(),
                farmer != null ? farmer.getId() : null,
                farmer != null ? farmer.getName() : null,
                order.getStatus(),
                order.getPaymentStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getCheckoutId(),
                items,
                toAddressResponse(order.getShippingAddress()));
    }

    private ShippingAddressResponse toAddressResponse(ShippingAddress s) {
        if (s == null) {
            return null;
        }
        return new ShippingAddressResponse(s.getFullName(), s.getPhone(), s.getLine1(),
                s.getLine2(), s.getCity(), s.getState(), s.getPincode());
    }

    // Builds a normal order from a pre-booking. Stock was already reserved at
    // booking time.
       // Builds a normal order from a pre-booking. Stock was already reserved at booking time.
    @Transactional
    public Order createFromPreBooking(PreBooking booking) {
        Order order = new Order();
        order.setBuyer(booking.getBuyer());
        order.setFarmer(booking.getProduct().getFarmer());
        order.setCheckoutId(UUID.randomUUID().toString());
        // The address was frozen at booking time, so the order gets a copy of it
        order.setShippingAddress(booking.getShippingAddress() != null
                ? booking.getShippingAddress().copy() : null);

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProduct(booking.getProduct());
        item.setQuantityKg(booking.getQuantityKg());
        item.setPriceAtPurchase(booking.getPriceAtBooking());
        order.getItems().add(item);

        order.setTotalAmount(booking.getPriceAtBooking()
                .multiply(BigDecimal.valueOf(booking.getQuantityKg())));

        Order saved = orderRepository.save(order);
        recordHistory(saved, null, OrderStatus.PLACED);
        eventPublisher.publishEvent(toEvent(OrderEventType.ORDER_PLACED, saved));
        return saved;
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus next, AuthenticatedUser user) {
        Order order = findOrder(orderId);
        assertCanChange(order, next, user);

        OrderStatus current = order.getStatus();
        if (!current.canMoveTo(next)) {
            throw new IllegalArgumentException(
                    "Cannot change order from " + current + " to " + next);
        }
        // The farmer packs only after the money is received
        if (next == OrderStatus.PACKED && order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalArgumentException("Order must be paid before it is packed");
        }
        // The farmer needs to know where to send it
        if (next == OrderStatus.PACKED && order.getShippingAddress() == null) {
            throw new IllegalArgumentException("Order must have a delivery address before it is packed");
        }

        // Cancelling gives the reserved stock back, in the same transaction
        if (next == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                inventoryService.addStock(item.getProduct().getId(), item.getQuantityKg());
                paymentService.refundIfPaid(order);
            }
        }

        order.setStatus(next);
        recordHistory(order, current, next);
        eventPublisher.publishEvent(toEvent(OrderEventType.ORDER_STATUS_CHANGED, order));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> getHistory(Long orderId, AuthenticatedUser user) {
        assertCanView(findOrder(orderId), user);
        return historyRepository.findByOrderIdOrderByChangedAtAsc(orderId).stream()
                .map(h -> new StatusHistoryResponse(h.getFromStatus(), h.getToStatus(), h.getChangedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id, AuthenticatedUser user) {
        Order order = findOrder(id);
        assertCanView(order, user);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getByFarmer(Long farmerId) {
        return orderRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Order not found"));
    }

    // Visible to: the buyer, a farmer who has a product in it, and admins
    // Visible to: the buyer, the farmer who sells it, and admins
    private void assertCanView(Order order, AuthenticatedUser user) {
        boolean isAdmin = user.role() == Role.ADMIN;
        boolean isBuyer = order.getBuyer().getId().equals(user.id());
        boolean isSeller = order.getFarmer() != null && order.getFarmer().getId().equals(user.id());

        if (!isAdmin && !isBuyer && !isSeller) {
            throw new ForbiddenException("You can only view your own orders");
        }
    }

    private void assertCanChange(Order order, OrderStatus next, AuthenticatedUser user) {
        if (user.role() == Role.ADMIN) {
            return;
        }
        if (next == OrderStatus.CANCELLED) {
            // Only the buyer who placed the order can cancel it
            if (!order.getBuyer().getId().equals(user.id())) {
                throw new ForbiddenException("You can only cancel your own orders");
            }
            return;
        }
        // Each order has exactly one farmer, so only that farmer moves it forward
        if (order.getFarmer() == null || !order.getFarmer().getId().equals(user.id())) {
            throw new ForbiddenException("You can only update your own orders");
        }
    }

    private OrderEvent toEvent(OrderEventType type, Order order) {
        User farmer = order.getFarmer();
        return new OrderEvent(UUID.randomUUID().toString(), type, order.getId(),
                order.getBuyer().getId(), order.getBuyer().getName(),
                farmer != null ? farmer.getId() : null,
                farmer != null ? farmer.getName() : null,
                order.getStatus().name(), order.getTotalAmount(),
                order.getItems().size(), LocalDateTime.now());
    }

}
