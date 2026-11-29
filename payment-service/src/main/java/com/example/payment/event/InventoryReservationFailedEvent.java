package com.example.payment.event;

public record InventoryReservationFailedEvent(
        Long orderId,
        Long productId,
        Integer requestedQuantity,
        Integer availableQuantity,
        String reason
) {
}
