package com.example.inventory.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderCreatedConsumer {

    @KafkaListener(topics = "order-created")
    public void consume(OrderCreatedEvent event) {

        log.info("Received OrderCreated event: {}", event);

    }
}
