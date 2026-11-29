package com.example.inventory.consumer;

import com.example.inventory.InventoryService;
import com.example.inventory.event.InventoryReservationFailedEvent;
import com.example.inventory.event.InventoryReservedEvent;
import com.example.inventory.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedConsumer {

    private final InventoryService inventoryService;
    private final KafkaTemplate<String, InventoryReservedEvent> reservedKafkaTemplate;
    private final KafkaTemplate<String, InventoryReservationFailedEvent> failedKafkaTemplate;

    @KafkaListener(topics = "order-created")
    public void consume(OrderCreatedEvent event) {

        log.info("Received OrderCreated event: {}", event);

        try {
            inventoryService.deduct(event.productId(), event.quantity());

            InventoryReservedEvent reservedEvent =
                    new InventoryReservedEvent(
                            event.orderId(),
                            event.productId(),
                            event.quantity(),
                            event.totalPrice()
                    );

            reservedKafkaTemplate.send(
                    "inventory-reserved",
                    event.orderId().toString(),
                    reservedEvent
            );

            log.info("Inventory reserved for order {}", event.orderId());

        } catch (IllegalStateException exception) {

            InventoryReservationFailedEvent failedEvent =
                    new InventoryReservationFailedEvent(
                            event.orderId(),
                            event.productId(),
                            event.quantity(),
                            inventoryService.getAvailableQuantity(event.productId()),
                            exception.getMessage()
                    );

            failedKafkaTemplate.send(
                    "inventory-reservation-failed",
                    event.orderId().toString(),
                    failedEvent
            );

            log.warn("Inventory reservation failed for order {}: {}",
                    event.orderId(), exception.getMessage());
        }
    }
}