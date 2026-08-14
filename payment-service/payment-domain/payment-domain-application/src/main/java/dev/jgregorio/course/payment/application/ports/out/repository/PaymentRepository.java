package dev.jgregorio.course.payment.application.ports.out.repository;

import dev.jgregorio.course.payment.entity.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findByOrderId(UUID orderId);
}
