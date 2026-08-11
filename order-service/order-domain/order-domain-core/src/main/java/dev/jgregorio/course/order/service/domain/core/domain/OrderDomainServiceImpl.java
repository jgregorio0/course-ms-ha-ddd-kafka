package dev.jgregorio.course.order.service.domain.core.domain;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Product;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Restaurant;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderDomainException;
import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.util.List;

import static dev.jgregorio.course.common.domain.DomainConstants.UTC_ZONE;

@Slf4j
public class OrderDomainServiceImpl implements OrderDomainService {

    @Override
    public OrderCreatedEvent initiate(Order order, Restaurant restaurant, DomainEventPublisher<OrderCreatedEvent> publisher) {
        validateRestaurant(restaurant);
        setOrderProductInformation(order, restaurant);
        order.validateOrder();
        order.initializeOrder();
        log.info("Order [{}] has been initialized", order.getId().getValue());
        return new OrderCreatedEvent(order, ZonedDateTime.now(UTC_ZONE), publisher);
    }

    private void setOrderProductInformation(Order order, Restaurant restaurant) {
        // TODO optimize
        order.getItems().forEach(
                item -> restaurant.getProducts().forEach(restaurantProduct -> {
            Product itemProduct = item.getProduct();
            if (itemProduct.equals(restaurantProduct)) {
                itemProduct.updateNameAndPrice(restaurantProduct);
            }
        }));
    }

    private void validateRestaurant(Restaurant restaurant) {
        if (!restaurant.isActive()) {
            throw new OrderDomainException(String.format("Restaurant [%s] is not active", restaurant.getId().getValue()));
        }

    }

    @Override
    public OrderPaidEvent pay(Order order, DomainEventPublisher<OrderPaidEvent> publisher) {
        order.pay();
        log.info("Order [{}] has been paid", order.getId().getValue());
        return new OrderPaidEvent(order, ZonedDateTime.now(UTC_ZONE), publisher);
    }

    @Override
    public void approve(Order order) {
        order.approve();
        log.info("Order [{}] has been approved", order.getId().getValue());
    }

    @Override
    public OrderCancelledEvent cancelPayment(Order order, List<String> failures, DomainEventPublisher<OrderCancelledEvent> publisher) {
        order.initCancel(failures);
        log.info("Order [{}] is cancelling", order.getId().getValue());
        return new OrderCancelledEvent(order, ZonedDateTime.now(UTC_ZONE), publisher);
    }

    @Override
    public void cancel(Order order, List<String> failures) {
        order.cancel(failures);
        log.info("Order [{}] has been cancelled", order.getId().getValue());
    }
}
