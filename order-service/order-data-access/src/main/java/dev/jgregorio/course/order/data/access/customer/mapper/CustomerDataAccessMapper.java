package dev.jgregorio.course.order.data.access.customer.mapper;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.order.data.access.customer.entity.CustomerEntity;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerDataAccessMapper {

    public Customer toCustomer(CustomerEntity customerEntity) {
        return new Customer(
                new CustomerId(customerEntity.getId()),
                customerEntity.getUsername(),
                customerEntity.getFirstName(),
                customerEntity.getLastName());
    }

    public CustomerEntity toCustomerEntity(Customer customer) {
        return new CustomerEntity(
                customer.getId().getValue(),
                customer.getUsername(),
                customer.getFirstName(),
                customer.getLastName());
    }
}
