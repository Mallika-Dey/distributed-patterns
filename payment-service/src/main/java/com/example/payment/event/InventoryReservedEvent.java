package com.example.payment.event;

import java.math.BigDecimal;

public record InventoryReservedEvent(
        Long orderId,
        Long productId,
        Integer quantity,
        BigDecimal totalPrice
) {
}
