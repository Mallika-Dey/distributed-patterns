package com.example.order.consumer;

import com.example.order.domain.OrderRepository;
import com.example.order.event.PaymentCompletedEvent;
import com.example.order.domain.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentCompletedConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(
            topics = "payment-completed",
            properties = {
                    "spring.json.value.default.type=com.example.order.event.PaymentCompletedEvent"
            }
    )
    public void consume(PaymentCompletedEvent event) {

        log.info("Received PaymentCompleted event: {}", event);

        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() ->
                        new RuntimeException("Order not found: " + event.orderId()));

        order.setStatus("CONFIRMED");

        orderRepository.save(order);

        log.info("Order {} confirmed after successful payment", event.orderId());
    }
}
