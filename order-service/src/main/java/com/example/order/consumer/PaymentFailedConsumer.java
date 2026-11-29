package com.example.order.consumer;

import com.example.order.domain.Order;
import com.example.order.domain.OrderRepository;
import com.example.order.event.OrderCancelledEvent;
import com.example.order.event.PaymentFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentFailedConsumer {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(
            topics = "payment-failed",
            properties = {
                    "spring.json.value.default.type=com.example.order.event.PaymentFailedEvent"
            }
    )
    public void consume(PaymentFailedEvent event) {

        log.info("Received PaymentFailed event: {}", event);

        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() ->
                        new RuntimeException("Order not found: " + event.orderId()));

        order.setStatus("CANCELLED");

        orderRepository.save(order);

        // Trigger inventory compensation
        OrderCancelledEvent cancelledEvent = new OrderCancelledEvent(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                event.reason()
        );

        kafkaTemplate.send(
                "order-cancelled",
                order.getId().toString(),
                cancelledEvent
        );

        log.info("Order {} cancelled due to payment failure", order.getId());
    }
}
