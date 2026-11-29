package com.example.order.event;

public record InventoryReservedEvent(
        Long orderId,
        Long productId,
        Integer quantity
) {
}
