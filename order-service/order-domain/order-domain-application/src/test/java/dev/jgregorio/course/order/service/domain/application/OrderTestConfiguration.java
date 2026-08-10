package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.ports.out.ai.order.OrderNoteInterpreter;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCancelledPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCreatedPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval.OrderPaidRestaurantRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.CustomerRepository;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.OrderRepository;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.RestaurantRepository;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainService;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainServiceImpl;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "dev.jgregorio.course")
public class OrderTestConfiguration {
    @Bean
    public OrderCreatedPaymentRequestMessagePublisher orderCreatedPaymentRequestMessagePublisher() {
        return Mockito.mock(OrderCreatedPaymentRequestMessagePublisher.class);
    }

    @Bean
    public OrderCancelledPaymentRequestMessagePublisher orderCancelledPaymentRequestMessagePublisher() {
        return Mockito.mock(OrderCancelledPaymentRequestMessagePublisher.class);
    }

    @Bean
    public OrderPaidRestaurantRequestMessagePublisher orderPaidRestaurantRequestMessagePublisher() {
        return Mockito.mock(OrderPaidRestaurantRequestMessagePublisher.class);
    }

    @Bean
    public OrderRepository orderRepository() {
        return Mockito.mock(OrderRepository.class);
    }

    @Bean
    public CustomerRepository customerRepository() {
        return Mockito.mock(CustomerRepository.class);
    }

    @Bean
    public RestaurantRepository restaurantRepository() {
        return Mockito.mock(RestaurantRepository.class);
    }

    @Bean
    public OrderDomainService orderDomainService() {
        return new OrderDomainServiceImpl();
    }

    @Bean
    public OrderNoteInterpreter orderNoteInterpreter() {
        return Mockito.mock(OrderNoteInterpreter.class);
    }


}
