package com.framaFriend.backend.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.framaFriend.backend.event.OrderEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Component 
@RequiredArgsConstructor 
public class OrderEventPublisher {

    public static final String TOPIC="order-events";
    private final KafkaTemplate<String,OrderEvent>kafkaTemplate;
    
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(OrderEvent event) {
        try {
            // The order id is the key, so all events of one order stay in order inside one partition
            kafkaTemplate.send(TOPIC, String.valueOf(event.orderId()), event)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Kafka send failed for {} of order {}", event.type(), event.orderId(), error);
                        }
                    });
        } catch (Exception e) {
            // Notifications are not critical: the order itself must never fail because Kafka is down
            log.error("Could not publish {} for order {}", event.type(), event.orderId(), e);
        }
    }
    
}
