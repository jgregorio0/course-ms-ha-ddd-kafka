package dev.jgregorio.course.order.service.domain.application.ports.out.repository;

import dev.jgregorio.course.order.service.domain.core.domain.entity.Customer;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {

    Optional<Customer> findById(UUID id);

    Customer save(Customer customer);
}
