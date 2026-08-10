package dev.jgregorio.course.restaurant.domain.application;

import dev.jgregorio.course.restaurant.domain.application.dto.RestaurantApprovalRequest;
import dev.jgregorio.course.restaurant.domain.application.exception.RestaurantApplicationServiceException;
import dev.jgregorio.course.restaurant.domain.application.mapper.RestaurantDataMapper;
import dev.jgregorio.course.restaurant.domain.application.port.out.message.OrderApprovedPublisher;
import dev.jgregorio.course.restaurant.domain.application.port.out.message.OrderRejectedPublisher;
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

@Slf4j
@Component
@AllArgsConstructor
public class RestaurantApprovalRequestHelper {

    private final RestaurantDomainService service;
    private final RestaurantRepository restaurantRepository;
    private final OrderApprovalRepository orderApprovalRepository;
    private final RestaurantDataMapper mapper;
    private final OrderApprovedPublisher approvedPublisher;
    private final OrderRejectedPublisher rejectedPublisher;


    @Transactional
    public OrderApprovalEvent persistOrderApproval(RestaurantApprovalRequest request) {
        log.info("Received approval request for order {}", request.getOrderId());
        List<String> failures = new ArrayList<>();
        Restaurant restaurant = findRestaurant(request);
        OrderApprovalEvent approvalEvent = service.approve(restaurant, failures, approvedPublisher, rejectedPublisher);
        orderApprovalRepository.save(restaurant.getOrderApproval());
        return approvalEvent;
    }

    private Restaurant findRestaurant(RestaurantApprovalRequest request) {
        Restaurant restaurant = mapper.restaurantApprovalRequestToRestaurant(request);
        Optional<Restaurant> foundOpt = restaurantRepository.findByRestaurant(restaurant);
        if (foundOpt.isEmpty()) {
            String message = String.format("Restaurant [{}] could not be found", restaurant.getId().getValue().toString());
            log.error(message);
            throw new RestaurantApplicationServiceException(message);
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

    ;
}
