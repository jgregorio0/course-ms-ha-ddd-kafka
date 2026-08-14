package dev.jgregorio.course.customer.infrastructure.data.access.adapter;

import dev.jgregorio.course.customer.application.ports.output.repository.CustomerRepository;
import dev.jgregorio.course.customer.domain.entity.Customer;
import dev.jgregorio.course.customer.infrastructure.data.access.mapper.CustomerDataAccessMapper;
import dev.jgregorio.course.customer.infrastructure.data.access.repository.CustomerJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class CustomerRepositoryImpl implements CustomerRepository {

    private final CustomerJpaRepository customerJpaRepository;

    private final CustomerDataAccessMapper customerDataAccessMapper;

    public CustomerRepositoryImpl(CustomerJpaRepository customerJpaRepository,
                                  CustomerDataAccessMapper customerDataAccessMapper) {
        this.customerJpaRepository = customerJpaRepository;
        this.customerDataAccessMapper = customerDataAccessMapper;
    }

    @Override
    public Customer createCustomer(Customer customer) {
        return customerDataAccessMapper.customerEntityToCustomer(
                customerJpaRepository.save(customerDataAccessMapper.customerToCustomerEntity(customer)));
    }
}
