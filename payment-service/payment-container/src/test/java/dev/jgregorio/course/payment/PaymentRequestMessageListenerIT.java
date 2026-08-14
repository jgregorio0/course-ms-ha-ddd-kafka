package dev.jgregorio.course.payment;


import dev.jgregorio.course.common.domain.valueobject.PaymentOrderStatus;
import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.application.ports.in.message.listener.PaymentRequestMessageListener;
import dev.jgregorio.course.payment.container.PaymentServiceApplication;
import dev.jgregorio.course.payment.data.access.outbox.entity.OrderOutboxEntity;
import dev.jgregorio.course.payment.data.access.outbox.repository.OrderOutboxJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PSQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static dev.jgregorio.course.saga.order.SagaConstants.ORDER_SAGA_NAME;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
@SpringBootTest(classes = PaymentServiceApplication.class)
public class PaymentRequestMessageListenerIT {

    @Autowired
    private PaymentRequestMessageListener listener;
    @Autowired
    private OrderOutboxJpaRepository repository;

    private final static String CUSTOMER_ID = "d215b5f8-0249-4dc5-89a3-51fd148cfb41";
    private final static BigDecimal PRICE = new BigDecimal("100");

    @Test
    void testDoublePayment() {
        String sagaId = UUID.randomUUID().toString();
        PaymentRequest request = getPaymentRequest(sagaId);
        listener.completePayment(request);
        try {
            listener.completePayment(request);
        } catch (DataAccessException e) {
            log.error("DataAccessException with state [{}] occurred while processing PaymentRequest",
                    ((PSQLException) Objects.requireNonNull(e.getRootCause())).getSQLState(),
                    e);
        }
        assertOrderOutbox(sagaId);
    }

    private void assertOrderOutbox(String sagaId) {
        Optional<OrderOutboxEntity> orderOutbox = repository.findByTypeAndSagaIdAndPaymentStatusAndOutboxStatus(
                ORDER_SAGA_NAME,
                UUID.fromString(sagaId),
                PaymentStatus.COMPLETED,
                OutboxStatus.STARTED);
        assertTrue(orderOutbox.isPresent());
    }

    private PaymentRequest getPaymentRequest(String sagaId) {
        return PaymentRequest.builder()
                .id(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .orderId(UUID.randomUUID().toString())
                .status(PaymentOrderStatus.PENDING)
                .customerId(CUSTOMER_ID)
                .price(PRICE)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void testDoublePaymentWithThreads() throws InterruptedException {
        String sagaId = UUID.randomUUID().toString();
        PaymentRequest request = getPaymentRequest(sagaId);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Callable<Object>> tasks = new ArrayList<>();
        tasks.add(Executors.callable(() -> {
            try {
                listener.completePayment(request);
            } catch (DataAccessException e) {
                log.error("DataAccessException with state [{}] occurred for thread 1 while processing PaymentRequest",
                        ((PSQLException) Objects.requireNonNull(e.getRootCause())).getSQLState(),
                        e);
            }
        }));
        tasks.add(Executors.callable(() -> {
            try {
                listener.completePayment(request);
            } catch (DataAccessException e) {
                log.error("DataAccessException with state [{}] occurred for thread 2 while processing PaymentRequest",
                        ((PSQLException) Objects.requireNonNull(e.getRootCause())).getSQLState(),
                        e);
            }
        }));
        executor.invokeAll(tasks);
        assertOrderOutbox(sagaId);
    }
}
