package com.example.order.event;

public record OrderCancelledEvent(Long orderId, Long productId, Integer quantity, String reason) {
}

