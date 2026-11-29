package com.example.order.event;

import java.math.BigDecimal;

public record PaymentFailedEvent(
        Long orderId,
        BigDecimal amount,
        String reason
) {}
