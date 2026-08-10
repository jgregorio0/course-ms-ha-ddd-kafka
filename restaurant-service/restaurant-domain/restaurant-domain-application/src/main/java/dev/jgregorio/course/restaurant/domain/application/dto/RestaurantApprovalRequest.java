package dev.jgregorio.course.restaurant.domain.application.dto;

import dev.jgregorio.course.common.domain.valueobject.RestaurantOrderStatus;
import dev.jgregorio.course.restaurant.domain.core.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Builder
@Getter
@AllArgsConstructor
public class RestaurantApprovalRequest {
    private String id;
    private String sagaId;
    private String restaurantId;
    private String orderId;
    private RestaurantOrderStatus status;
    private List<Product> products;
    BigDecimal price;
    Instant createdAt;
}
