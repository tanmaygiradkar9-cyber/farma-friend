package com.framaFriend.backend.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import com.framaFriend.backend.messaging.OrderEventPublisher;

@Configuration 
public class KafkaTopicConfig {
    public NewTopic orderEventsTopic(){
        return TopicBuilder.name(OrderEventPublisher.TOPIC).partitions(3).replicas(1).build();

    }
    
}
