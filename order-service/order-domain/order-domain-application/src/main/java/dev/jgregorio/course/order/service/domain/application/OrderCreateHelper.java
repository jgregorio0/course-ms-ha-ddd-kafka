package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.common.domain.valueobject.OrderPreferences;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderCommand;
import dev.jgregorio.course.order.service.domain.application.mapper.OrderDataMapper;
import dev.jgregorio.course.order.service.domain.application.ports.out.ai.order.OrderNoteInterpreter;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCreatedPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.CustomerRepository;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.OrderRepository;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.RestaurantRepository;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainService;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Customer;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Restaurant;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderDomainException;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@AllArgsConstructor
public class OrderCreateHelper {

    private final OrderDomainService orderDomainService;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderDataMapper orderDataMapper;
    private final OrderNoteInterpreter orderNoteInterpreter;
    private final OrderCreatedPaymentRequestMessagePublisher createdPublisher;

    @Transactional
    public OrderCreatedEvent persistOrder(CreateOrderCommand command) {
        checkCustomer(command.getCustomerId());
        Restaurant restaurant = checkRestaurant(command);
        Order order = orderDataMapper.createOrderCommandToOrder(command);
        updateOrderPreferences(order, command.getOrderNotes());
        OrderCreatedEvent orderCreatedEvent = orderDomainService.initiate(order, restaurant, createdPublisher);
        Order savedOrder = saveOrder(order);
        log.info("Order with id [{}] created", savedOrder.getId().getValue());
        return orderCreatedEvent;
    }

    private void updateOrderPreferences(Order order, String orderNotes) {
        try {
            OrderPreferences preferences = orderNotes == null || orderNotes.isBlank()
                    ? OrderPreferences.builder().build()
                    : orderNoteInterpreter.interpret(orderNotes);
            order.updatePreferences(preferences);
        } catch (Exception e) {
            log.warn("Order notes interpretation failed for notes: {}", orderNotes);
            order.updatePreferences(OrderPreferences.builder().build());
        }
    }


    private void checkCustomer(@NotNull UUID customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        if (customer.isEmpty()) {
            log.warn("Customer with id [{}] not found", customerId);
            throw new OrderDomainException(String.format("Customer with id [%s] not found", customerId));
        }
    }

    private Restaurant checkRestaurant(CreateOrderCommand command) {
        Restaurant restaurant = orderDataMapper.createOrderCommandToRestaurant(command);
        Optional<Restaurant> found = restaurantRepository.findByRestaurant(restaurant);
        if (found.isEmpty()) {
            log.warn("Restaurant with id [{}] not found", command.getRestaurantId());
            throw new OrderDomainException(String.format("Restaurant with id [%s] not found", command.getRestaurantId()));
        }
        return found.get();
    }

    private Order saveOrder(Order order) {
        Order saved = orderRepository.save(order);
        if (saved == null) {
            throw new OrderDomainException("Could not save order");
        }
        log.info("Order with id [{}] saved", saved.getId().getValue());
        return saved;
    }

}
