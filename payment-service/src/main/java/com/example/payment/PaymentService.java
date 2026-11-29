package com.example.payment;

import com.example.payment.domain.Payment;
import com.example.payment.domain.PaymentStatus;
import com.example.payment.event.InventoryReservedEvent;
import com.example.payment.event.PaymentCompletedEvent;
import com.example.payment.event.PaymentFailedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void processPayment(InventoryReservedEvent event) {

        // Basic duplicate-event protection
        if (paymentRepository.findByOrderId(event.orderId()).isPresent()) {
            System.out.println("Payment already processed for order: " + event.orderId());
            return;
        }

        Payment payment = new Payment();
        payment.setOrderId(event.orderId());
        payment.setAmount(event.totalPrice());

        // Simulate payment gateway
        if (event.totalPrice().compareTo(new java.math.BigDecimal("1000")) > 0) {

            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Insufficient funds (simulated)");

            paymentRepository.save(payment);

            kafkaTemplate.send(
                    "payment-failed",
                    event.orderId().toString(),
                    new PaymentFailedEvent(
                            event.orderId(),
                            event.totalPrice(),
                            "Insufficient funds (simulated)"
                    )
            );

            System.out.println("Payment failed for order: " + event.orderId());

        } else {

            payment.setStatus(PaymentStatus.COMPLETED);

            paymentRepository.save(payment);

            kafkaTemplate.send(
                    "payment-completed",
                    event.orderId().toString(),
                    new PaymentCompletedEvent(
                            event.orderId(),
                            event.totalPrice()
                    )
            );

            System.out.println("Payment completed for order: " + event.orderId());
        }
    }
}