package com.framaFriend.backend.service;

import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.NotificationResponse;
import com.framaFriend.backend.dto.PageResponse;
import com.framaFriend.backend.entity.Notification;
import com.framaFriend.backend.event.OrderEvent;
import com.framaFriend.backend.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class NotificationService {

        private static final int MAX_PAGE_SIZE = 50;

    private final NotificationRepository notificationRepository;

    // Called by the Kafka consumer
    @Transactional
    public void createFor(OrderEvent event) {
        switch (event.type()) {
            case ORDER_PLACED -> {
                if (event.farmerId() != null) {
                    save(event, event.farmerId(), "NEW_ORDER", "New order #" + event.orderId()
                            + " from " + event.buyerName() + ": " + event.itemCount()
                            + " item(s), total Rs " + event.totalAmount());
                }
            }
            case ORDER_STATUS_CHANGED -> {
                save(event, event.buyerId(), "ORDER_UPDATE",
                        "Your order #" + event.orderId() + " is now " + event.status());
                if ("CANCELLED".equals(event.status()) && event.farmerId() != null) {
                    save(event, event.farmerId(), "ORDER_CANCELLED",
                            "Order #" + event.orderId() + " was cancelled");
                }
            }
                        case ORDER_PAID -> {
                if (event.farmerId() != null) {
                    save(event, event.farmerId(), "ORDER_PAID",
                            "Order #" + event.orderId() + " is paid. You can pack it now");
                }
            }
        }
    }

    private void save(OrderEvent event, Long userId, String type, String message) {
        // Kafka can deliver a message twice: the second time we simply skip it
        if (notificationRepository.existsByEventIdAndUserId(event.eventId(), userId)) {
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setEventId(event.eventId());
        notification.setType(type);
        notification.setMessage(message);
        notification.setOrderId(event.orderId());
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(Long userId, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be 0 or more");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        Page<Notification> result = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));

        return new PageResponse<>(result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), result.isLast());
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return notificationRepository.countByUserIdAndSeenFalse(userId);
    }

    @Transactional
    public void markSeen(Long id, Long userId) {
        // Looked up by id AND owner, so someone else's notification looks like "not found"
        Notification notification = notificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found"));
        notification.setSeen(true);
    }

    @Transactional 
    public int markAllSeen(Long userId) {
        return notificationRepository.markAllSeen(userId);
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getMessage(),
                n.getOrderId(), n.isSeen(), n.getCreatedAt());
    }
    
}
