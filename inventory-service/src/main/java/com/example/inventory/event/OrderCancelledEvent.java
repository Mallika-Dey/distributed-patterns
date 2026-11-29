package com.example.inventory.event;

public record OrderCancelledEvent(Long orderId, Long productId, Integer quantity, String reason) {
}

