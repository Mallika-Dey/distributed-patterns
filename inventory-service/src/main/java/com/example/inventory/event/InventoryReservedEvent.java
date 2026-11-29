package com.example.inventory.event;

public record InventoryReservedEvent(
        Long orderId,
        Long productId,
        Integer quantity
) {
}
