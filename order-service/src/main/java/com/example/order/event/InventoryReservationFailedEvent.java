package com.example.order.event;

public record InventoryReservationFailedEvent(
        Long orderId,
        Long productId,
        Integer requestedQuantity,
        Integer availableQuantity,
        String reason
) {
}
