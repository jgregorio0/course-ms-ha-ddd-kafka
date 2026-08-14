package dev.jgregorio.course.customer.application.ports.output.repository;


import dev.jgregorio.course.customer.domain.entity.Customer;

public interface CustomerRepository {

    Customer createCustomer(Customer customer);
}
