package dev.jgregorio.course.customer.application.ports.input.service;


import dev.jgregorio.course.customer.application.create.CreateCustomerCommand;
import dev.jgregorio.course.customer.application.create.CreateCustomerResponse;
import jakarta.validation.Valid;

public interface CustomerApplicationService {

    CreateCustomerResponse createCustomer(@Valid CreateCustomerCommand createCustomerCommand);

}
