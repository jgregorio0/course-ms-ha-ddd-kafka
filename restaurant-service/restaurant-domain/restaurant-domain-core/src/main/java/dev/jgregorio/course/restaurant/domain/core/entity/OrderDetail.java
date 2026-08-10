package dev.jgregorio.course.restaurant.domain.core.entity;

import dev.jgregorio.course.common.domain.entity.BaseEntity;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
public class OrderDetail extends BaseEntity<OrderId> {

    private OrderStatus status;
    private Money totalAmount;
    private final List<Product> products;

    @Builder
    public OrderDetail(OrderId id, List<Product> products, Money totalAmount, OrderStatus status) {
        setId(id);
        this.products = products;
        this.totalAmount = totalAmount;
        this.status = status;
    }
}
