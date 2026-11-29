package com.example.order.event;

import java.math.BigDecimal;

public record PaymentCompletedEvent(
        Long orderId,
        BigDecimal amount
) {}
