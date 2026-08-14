package dev.jgregorio.course.restaurant.domain.application;

import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.domain.application.dto.RestaurantApprovalRequest;
import dev.jgregorio.course.restaurant.domain.application.exception.RestaurantApplicationServiceException;
import dev.jgregorio.course.restaurant.domain.application.exception.RestaurantNotFoundException;
import dev.jgregorio.course.restaurant.domain.application.mapper.RestaurantDataMapper;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.OrderOutboxMessage;
import dev.jgregorio.course.restaurant.domain.application.outbox.schedule.OrderOutboxHelper;
import dev.jgregorio.course.restaurant.domain.application.port.out.message.RestaurantApprovalResponseMessagePublisher;
import dev.jgregorio.course.restaurant.domain.application.port.out.repository.OrderApprovalRepository;
import dev.jgregorio.course.restaurant.domain.application.port.out.repository.RestaurantRepository;
import dev.jgregorio.course.restaurant.domain.core.RestaurantDomainService;
import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovalEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@AllArgsConstructor
public class RestaurantApprovalRequestHelper {

    private final RestaurantDomainService service;
    private final RestaurantRepository restaurantRepository;
    private final OrderApprovalRepository orderApprovalRepository;
    private final RestaurantDataMapper mapper;
    private final OrderOutboxHelper helper;
    private final RestaurantApprovalResponseMessagePublisher publisher;

    @Transactional
    public void persistOrderApproval(RestaurantApprovalRequest request) {
        // NOTE to prevent double processing take into account that
        // persistOrderApproval is called by kafka listener that process messages in bulk.
        // If a single message failed, the whole batch will be processed again.
        // If a messages has been processed already, publish approval response to improve resiliency.
        Optional<OrderOutboxMessage> messageOpt = helper.getCompletedMessage(UUID.fromString(request.getSagaId()));
        if (messageOpt.isPresent()) {
            publisher.publish(messageOpt.get(), helper::updateOutboxStatus);
            log.info("An outbox message with saga id [{}] is already processed", request.getSagaId());
            return;
        }
        log.info("Received approval request for order {}", request.getOrderId());
        OrderApprovalEvent event = approveOrder(request);
        helper.save(
                mapper.orderApprovalEventToApprovalEventPayload(event),
                event.getOrderApproval().getStatus(),
                OutboxStatus.STARTED,
                UUID.fromString(request.getSagaId()));
    }

    private OrderApprovalEvent approveOrder(RestaurantApprovalRequest request) {
        List<String> failures = new ArrayList<>();
        Restaurant restaurant = findRestaurant(request);
        OrderApprovalEvent event = service.approve(restaurant, failures);
        orderApprovalRepository.save(restaurant.getOrderApproval());
        return event;
    }

    private Restaurant findRestaurant(RestaurantApprovalRequest request) {
        Restaurant restaurant = mapper.restaurantApprovalRequestToRestaurant(request);
        Optional<Restaurant> foundOpt = restaurantRepository.findByRestaurant(restaurant);
        if (foundOpt.isEmpty()) {
            String message = String.format("Restaurant [{}] could not be found", restaurant.getId().getValue().toString());
            log.error(message);
            throw new RestaurantNotFoundException(message);
        }
        Restaurant found = foundOpt.get();
        restaurant.setActive(found.getActive());
        restaurant.getOrderDetail().getProducts().forEach(product -> {
            found.getOrderDetail().getProducts().forEach(productFound -> {
                if (productFound.getId().equals(product.getId())) {
                    product.updateWithConfirmedNamePriceAndAvailability(productFound.getName(), productFound.getPrice(), productFound.isAvailable());
                }
            });
        });

        return restaurant;
    }
}
