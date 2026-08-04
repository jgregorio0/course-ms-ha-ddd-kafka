package dev.jgregorio.course.order.service.domain.application.dto.message;

import dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus;
import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class RestaurantApprovalResponse {

    private final String id;
    private final String sagaId;
    private final String orderId;
    private final String restaurantId;
    private final Instant createdAt;
    private final OrderApprovalStatus status;
    private final List<String> failures;

}
