package com.example.inventory.event;

import java.math.BigDecimal;

public record InventoryReservedEvent(
        Long orderId,
        Long productId,
        Integer quantity,
        BigDecimal totalPrice
) {
}
