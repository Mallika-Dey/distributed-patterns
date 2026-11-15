package com.example.order;

public record OrderCreatedEvent(
        Long orderId,
        Long productId,
        Integer quantity
) {
}
