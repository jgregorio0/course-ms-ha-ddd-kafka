package dev.jgregorio.course.restaurant.domain.core.entity;

import dev.jgregorio.course.common.domain.entity.AggregateRoot;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus;
import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.core.valueobject.OrderApprovalId;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;


@Getter
public class Restaurant extends AggregateRoot<RestaurantId> {

    private OrderApproval orderApproval;
    private Boolean active;
    private final OrderDetail orderDetail;

    @Builder
    public Restaurant(RestaurantId id, OrderApproval orderApproval, Boolean active, OrderDetail orderDetail) {
        setId(id);
        this.orderApproval = orderApproval;
        this.active = active;
        this.orderDetail = orderDetail;
    }

    public void validateOrder(List<String> failures) {
        if (OrderStatus.PAID != orderDetail.getStatus()) {
            failures.add(String.format("Order [%s] has been paid and is not paid yet", orderDetail.getId().getValue().toString()));
        }
        Money totalAmount = orderDetail.getProducts().stream().map(product -> {
            if (!product.isAvailable()) {
                failures.add(String.format("Product [%s] is not available", product.getId().getValue().toString()));
            }
            return product.getPrice().multiply(product.getQuantity());
        }).reduce(Money.ZERO, Money::add);
        if (!totalAmount.equals(orderDetail.getTotalAmount())) {
            failures.add(String.format("Order [%s] total amount is not correct", orderDetail.getId().getValue().toString()));
        }
    }

    public OrderApproval initOrderApproval(OrderApprovalStatus status) {
        return OrderApproval.builder()
                .orderId(orderDetail.getId())
                .restaurantId(getId())
                .id(new OrderApprovalId(UUID.randomUUID()))
                .status(status)
                .build();
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
