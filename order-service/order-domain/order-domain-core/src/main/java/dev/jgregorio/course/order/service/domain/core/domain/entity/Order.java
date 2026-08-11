package dev.jgregorio.course.order.service.domain.core.domain.entity;


import dev.jgregorio.course.common.domain.entity.AggregateRoot;
import dev.jgregorio.course.common.domain.valueobject.*;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderDomainException;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.OrderItemId;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.StreetAddress;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.TrackingId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Getter
public class Order extends AggregateRoot<OrderId> {

    public static final String FAILURE_MESSAGE_DELIMITER = ",";

    private final CustomerId customerId;
    private final RestaurantId restaurantId;
    private final StreetAddress deliveryAddress;
    private final Money price;
    private final List<OrderItem> items;

    private TrackingId trackingId;
    private OrderStatus status;
    private List<String> failures;
    private OrderPreferences preferences;

    @Builder
    public Order(OrderId orderId, CustomerId customerId, RestaurantId restaurantId, StreetAddress deliveryAddress, Money price, List<OrderItem> items, TrackingId trackingId, OrderStatus status, List<String> failures, OrderPreferences preferences) {
        super.setId(orderId);
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.deliveryAddress = deliveryAddress;
        this.price = price;
        this.items = items;
        this.trackingId = trackingId;
        this.status = status;
        this.failures = failures;
        this.preferences = preferences;
    }

    @Builder
    public Order(OrderId orderId, CustomerId customerId, RestaurantId restaurantId, StreetAddress deliveryAddress, Money price, List<OrderItem> items, TrackingId trackingId, OrderStatus status, List<String> failures) {
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.deliveryAddress = deliveryAddress;
        this.price = price;
        this.items = items;
        this.trackingId = trackingId;
        this.status = status;
        this.failures = failures;
    }

    public void initializeOrder() {
        setId(new OrderId(UUID.randomUUID()));
        trackingId = new TrackingId(UUID.randomUUID());
        status = OrderStatus.PENDING;
        initializeOrderItems();
    }

    private void initializeOrderItems() {
        long itemId = 1;
        for (OrderItem item : items) {
            item.initializaOrderItem(super.getId(), new OrderItemId(itemId++));
        }
    }

    public void validateOrder() {
        validateInitialOrder();
        validateTotalPrice();
        validateItemsPrice();
    }

    private void validateInitialOrder() {
        if (status != null || getId() != null) {
            throw new OrderDomainException("Order must be in correct state for initialization");
        }
    }

    private void validateTotalPrice() {
        if (price == null || !price.isGreaterThanZero()) {
            throw new OrderDomainException("Price must be greater than zero");
        }
    }

    private void validateItemsPrice() {
        Money orderItemsTotal = items.stream().map(orderItem -> {
            validateItemPrice(orderItem);
            return orderItem.getSubTotal();
        }).reduce(Money.ZERO, Money::add);
        if (!price.equals(orderItemsTotal)) {
            throw new OrderDomainException(
                    String.format("Total price [%s] must be equal to order items total [%s]", price.getAmount(), orderItemsTotal.getAmount()));
        }
    }

    private void validateItemPrice(OrderItem orderItem) {
        if (!orderItem.isPriceValid()) {
            throw new OrderDomainException(
                    String.format("Order item price [%s] is not valid for product [%s]", orderItem.getPrice().getAmount(), orderItem.getProduct().getId().getValue()));
        }
    }

    public void pay() {
        if (status != OrderStatus.PENDING) {
            throw new OrderDomainException("Order status must be pending for pay");
        }
        status = OrderStatus.PAID;
    }

    public void approve() {
        if (status != OrderStatus.PAID) {
            throw new OrderDomainException("Order status must be paid for approve");
        }
        status = OrderStatus.APPROVED;
    }

    public void initCancel(List<String> failures) {
        if (status != OrderStatus.PAID) {
            throw new OrderDomainException("Order status must be paid for init cancel");
        }
        status = OrderStatus.CANCELLING;
        updateFailureMessage(failures);
    }

    private void updateFailureMessage(List<String> failures) {
        if (this.failures == null) {
            this.failures = new ArrayList<>();
        }
        this.failures.addAll(failures);
    }

    public void cancel(List<String> failures) {
        if (!(status == OrderStatus.CANCELLING || status == OrderStatus.PENDING)) {
            throw new OrderDomainException("Order status must be cancelling or pending for cancel");
        }
        status = OrderStatus.CANCELLED;
        updateFailureMessages(failures);
    }

    private void updateFailureMessages(List<String> failures) {
        if (this.failures != null && failures != null) {
            this.failures.addAll(failures.stream().filter(message -> !message.isEmpty()).toList());
        }
        if (this.failures == null) {
            this.failures = failures;
        }
    }

    public void updatePreferences(OrderPreferences preferences) {
        this.preferences = preferences;
    }
}
