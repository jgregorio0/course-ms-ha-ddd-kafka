package dev.jgregorio.course.customer.domain;


import dev.jgregorio.course.customer.domain.entity.Customer;
import dev.jgregorio.course.customer.domain.event.CustomerCreatedEvent;

public interface CustomerDomainService {

    CustomerCreatedEvent validateAndInitiateCustomer(Customer customer);

}
