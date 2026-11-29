package com.example.order.consumer;

import com.example.order.domain.Order;
import com.example.order.domain.OrderRepository;
import com.example.order.event.InventoryReservationFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryReservationFailedConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(
            topics = "inventory-reservation-failed",
            properties = {
                    "spring.json.value.default.type=com.example.order.event.InventoryReservationFailedEvent"
            }
    )
    public void consume(InventoryReservationFailedEvent event) {

        log.info("Received InventoryReservationFailed event: {}", event);

        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() ->
                        new RuntimeException("Order not found: " + event.orderId()));

        order.setStatus("CANCELLED");
        orderRepository.save(order);

        log.warn("Order {} cancelled. Reason: {}",
                event.orderId(), event.reason());
    }
}
