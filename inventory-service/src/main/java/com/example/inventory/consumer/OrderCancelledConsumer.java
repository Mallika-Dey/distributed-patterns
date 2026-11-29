package com.example.inventory.consumer;

import com.example.inventory.InventoryService;
import com.example.inventory.event.OrderCancelledEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCancelledConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(
            topics = "order-cancelled",
            properties = {
                    "spring.json.value.default.type=com.example.inventory.event.OrderCancelledEvent"
            }
    )
    public void consume(OrderCancelledEvent event) {

        log.info("Received OrderCancelled event: {}", event);

        inventoryService.restore(
                event.productId(),
                event.quantity()
        );

        log.info("Inventory restored for order: {}", event.orderId());
    }
}