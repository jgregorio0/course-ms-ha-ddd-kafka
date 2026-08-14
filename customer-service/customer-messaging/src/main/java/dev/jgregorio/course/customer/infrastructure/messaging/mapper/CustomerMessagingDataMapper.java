package dev.jgregorio.course.customer.infrastructure.messaging.mapper;

import dev.jgregorio.course.customer.domain.event.CustomerCreatedEvent;
import dev.jgregorio.course.kafka.order.avro.model.CustomerAvroModel;
import org.springframework.stereotype.Component;

@Component
public class CustomerMessagingDataMapper {

    public CustomerAvroModel toCustomerAvroModel(CustomerCreatedEvent event) {
        return CustomerAvroModel.newBuilder()
                .setId(event.getCustomer().getId().getValue())
                .setUsername(event.getCustomer().getUsername())
                .setFirstName(event.getCustomer().getFirstName())
                .setLastName(event.getCustomer().getLastName())
                .build();
    }
}
