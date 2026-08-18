package dev.jgregorio.course.order.service.domain.application.outbox.model.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PaymentOrderEventPayload {

    @JsonProperty
    private String id;
    @JsonProperty
    private String sagaId;
    @JsonProperty
    private String paymentId;
    @JsonProperty
    private String customerId;
    @JsonProperty
    private String orderId;
    @JsonProperty
    private BigDecimal price;
    @JsonProperty
    private ZonedDateTime createdAt;
    @JsonProperty
    private String paymentStatus;
    @JsonProperty
    private List<String> failures;
}
