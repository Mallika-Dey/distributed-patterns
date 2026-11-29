package com.example.order.event;

public record OrderCreatedEvent(
        Long orderId,
        Long productId,
        Integer quantity
) {
}
