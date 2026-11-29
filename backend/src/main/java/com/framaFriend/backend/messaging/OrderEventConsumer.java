package com.framaFriend.backend.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.framaFriend.backend.event.OrderEvent;
import com.framaFriend.backend.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Component 
@RequiredArgsConstructor 
public class OrderEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = OrderEventPublisher.TOPIC)
    public void onOrderEvent(@Payload OrderEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        log.info("Received {} for order {} (partition {})", event.type(), event.orderId(), partition);
        notificationService.createFor(event);
    }
    
}
