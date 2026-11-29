package com.example.payment.event;

import java.math.BigDecimal;

public record PaymentCompletedEvent(
        Long orderId,
        BigDecimal amount
) {}
