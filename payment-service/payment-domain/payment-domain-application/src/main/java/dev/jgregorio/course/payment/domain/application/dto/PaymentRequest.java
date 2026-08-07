package dev.jgregorio.course.payment.domain.application.dto;

import dev.jgregorio.course.common.domain.valueobject.PaymentOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Builder
@AllArgsConstructor
@Getter
public class PaymentRequest {
    private String id;
    private String sagaId;
    private String orderId;
    private String customerId;
    private BigDecimal price;
    private Instant createdAt;
    private PaymentOrderStatus status;

    public void setStatus(PaymentOrderStatus status) {
        this.status = status;
    }

}
