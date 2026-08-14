package dev.jgregorio.course.customer.application.ports.output.message.publisher;


import dev.jgregorio.course.customer.domain.event.CustomerCreatedEvent;

public interface CustomerMessagePublisher {

    void publish(CustomerCreatedEvent customerCreatedEvent);

}