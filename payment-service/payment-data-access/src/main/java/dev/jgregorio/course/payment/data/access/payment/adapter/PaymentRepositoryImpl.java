package dev.jgregorio.course.payment.data.access.payment.adapter;


import dev.jgregorio.course.payment.data.access.payment.mapper.PaymentDataAccessMapper;
import dev.jgregorio.course.payment.data.access.payment.repository.PaymentJpaRepository;
import dev.jgregorio.course.payment.domain.application.ports.out.repository.PaymentRepository;
import dev.jgregorio.course.payment.domain.entity.Payment;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@AllArgsConstructor
public class PaymentRepositoryImpl implements PaymentRepository {

    private final PaymentJpaRepository paymentJpaRepository;
    private final PaymentDataAccessMapper paymentDataAccessMapper;

    @Override
    public Payment save(Payment payment) {
        return paymentDataAccessMapper
                .paymentEntityToPayment(paymentJpaRepository
                        .save(paymentDataAccessMapper.paymentToPaymentEntity(payment)));
    }

    @Override
    public Optional<Payment> findByOrderId(UUID orderId) {
        return paymentJpaRepository.findByOrderId(orderId)
                .map(paymentDataAccessMapper::paymentEntityToPayment);
    }
}
