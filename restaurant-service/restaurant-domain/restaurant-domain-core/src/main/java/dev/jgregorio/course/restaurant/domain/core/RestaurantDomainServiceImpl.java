package dev.jgregorio.course.restaurant.domain.core;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;
import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovalEvent;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovedEvent;
import dev.jgregorio.course.restaurant.domain.core.event.OrderRejectedEvent;
import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.util.List;

import static dev.jgregorio.course.common.domain.DomainConstants.UTC_ZONE;

@Slf4j
public class RestaurantDomainServiceImpl implements RestaurantDomainService {

    @Override
    public OrderApprovalEvent approve(Restaurant restaurant, List<String> failures, DomainEventPublisher<OrderApprovedEvent> approvedPublisher, DomainEventPublisher<OrderRejectedEvent> rejectedPublisher) {
        log.info("Validating order [{}]", restaurant.getOrderDetail().getId().getValue());
        restaurant.validateOrder(failures);
        if (!failures.isEmpty()) {
            log.info("Order is rejected for order [{}]", restaurant.getOrderDetail().getId().getValue());
            OrderApproval orderApproval = restaurant.initOrderApproval(OrderApprovalStatus.REJECTED);
            return new OrderRejectedEvent(
                    orderApproval,
                    restaurant.getId(),
                    failures,
                    ZonedDateTime.now(UTC_ZONE),
                    rejectedPublisher);
        }
        log.info("Order is approved for order [{}]", restaurant.getOrderDetail().getId().getValue());
        OrderApproval orderApproval = restaurant.initOrderApproval(OrderApprovalStatus.APPROVED);
        return new OrderApprovedEvent(
                orderApproval,
                restaurant.getId(),
                failures,
                ZonedDateTime.now(UTC_ZONE),
                approvedPublisher);
    }
}
