package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.ports.out.ai.order.OrderNoteInterpreter;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.PaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval.ApprovalRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.*;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainService;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainServiceImpl;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "dev.jgregorio.course")
public class OrderTestConfiguration {
    @Bean
    public PaymentRequestMessagePublisher paymentRequestMessagePublisher() {
        return Mockito.mock(PaymentRequestMessagePublisher.class);
    }

    @Bean
    public ApprovalRequestMessagePublisher approvalRequestMessagePublisher() {
        return Mockito.mock(ApprovalRequestMessagePublisher.class);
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

    @Bean
    public PaymentOutboxRepository paymentOutboxRepository() {
        return Mockito.mock(PaymentOutboxRepository.class);
    }

    @Bean
    public ApprovalOutboxRepository approvalOutboxRepository() {
        return Mockito.mock(ApprovalOutboxRepository.class);
    }
}
