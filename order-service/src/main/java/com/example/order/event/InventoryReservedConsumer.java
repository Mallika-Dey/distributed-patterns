package com.example.order.event;

import com.example.order.OrderRepository;
import com.example.order.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryReservedConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(
            topics = "inventory-reserved",
            properties = {
                    "spring.json.value.default.type=com.example.order.event.InventoryReservedEvent"
            }
    )
    public void consume(InventoryReservedEvent event) {

        log.info("Received InventoryReserved event: {}", event);

        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() ->
                        new RuntimeException("Order not found: " + event.orderId()));

        order.setStatus("CONFIRMED");

        orderRepository.save(order);

        log.info("Order {} confirmed successfully", event.orderId());
    }
}