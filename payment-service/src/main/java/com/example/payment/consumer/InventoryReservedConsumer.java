package com.example.payment.consumer;

import com.example.payment.PaymentService;
import com.example.payment.event.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryReservedConsumer {
    private final PaymentService paymentService;

    @KafkaListener(
            topics = "inventory-reserved",
            groupId = "payment-service-group",
            properties = {
                    "spring.json.value.default.type=com.example.payment.event.InventoryReservedEvent"
            }
    )
    public void consume(InventoryReservedEvent event) {

        System.out.println("Received InventoryReserved event for order: " + event.orderId());

        paymentService.processPayment(event);
    }
}
