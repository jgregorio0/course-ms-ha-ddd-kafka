package dev.jgregorio.course.order.data.access.customer.adapter;

import dev.jgregorio.course.order.data.access.customer.mapper.CustomerDataAccessMapper;
import dev.jgregorio.course.order.data.access.customer.repository.CustomerJpaRepository;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.CustomerRepository;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Customer;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@AllArgsConstructor
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final CustomerJpaRepository repository;
    private final CustomerDataAccessMapper mapper;

    @Override
    public Optional<Customer> findById(UUID id) {
        return repository.findById(id).map(mapper::toCustomer);
    }

    @Override
    @Transactional
    public Customer save(Customer customer) {
        return mapper.toCustomer(
                repository.save(
                        mapper.toCustomerEntity(customer)));
    }
}
