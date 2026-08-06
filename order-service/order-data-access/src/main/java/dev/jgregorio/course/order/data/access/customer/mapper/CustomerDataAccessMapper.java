package dev.jgregorio.course.order.data.access.customer.mapper;

import dev.jgregorio.course.common.domain.valueobject.*;
import dev.jgregorio.course.order.data.access.customer.entity.CustomerEntity;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerDataAccessMapper {

    public Customer customerEntityToCustomer(CustomerEntity customerEntity) {
        return new Customer(new CustomerId(customerEntity.getId()));
    }
}
