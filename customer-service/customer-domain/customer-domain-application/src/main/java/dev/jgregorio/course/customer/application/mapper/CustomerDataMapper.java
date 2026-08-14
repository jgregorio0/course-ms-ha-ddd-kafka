package dev.jgregorio.course.customer.application.mapper;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.customer.application.create.CreateCustomerCommand;
import dev.jgregorio.course.customer.application.create.CreateCustomerResponse;
import dev.jgregorio.course.customer.domain.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerDataMapper {

    public Customer createCustomerCommandToCustomer(CreateCustomerCommand createCustomerCommand) {
        return new Customer(new CustomerId(createCustomerCommand.getCustomerId()),
                createCustomerCommand.getUsername(),
                createCustomerCommand.getFirstName(),
                createCustomerCommand.getLastName());
    }

    public CreateCustomerResponse customerToCreateCustomerResponse(Customer customer, String message) {
        return new CreateCustomerResponse(customer.getId().getValue(), message);
    }
}
