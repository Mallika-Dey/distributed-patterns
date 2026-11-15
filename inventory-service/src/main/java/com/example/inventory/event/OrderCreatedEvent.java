package com.example.inventory.event;

public record OrderCreatedEvent(
        Long orderId,
        Long productId,
        Integer quantity
) {
}