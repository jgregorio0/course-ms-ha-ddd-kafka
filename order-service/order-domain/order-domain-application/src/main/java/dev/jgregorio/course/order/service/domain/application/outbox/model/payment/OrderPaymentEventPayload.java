package dev.jgregorio.course.order.service.domain.application.outbox.model.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.saga.SagaStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class OrderPaymentEventPayload {
    @JsonProperty
    private String orderId;
    @JsonProperty
    private String customerId;
    @JsonProperty
    private BigDecimal price;
    @JsonProperty
    private ZonedDateTime createdAt;
    @JsonProperty
    private String paymentOrderStatus;

}
