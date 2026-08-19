package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.dto.message.CustomerModel;
import dev.jgregorio.course.order.service.domain.application.mapper.OrderDataMapper;
import dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.customer.CustomerMessageListener;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.CustomerRepository;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Customer;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderDomainException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class CustomerMessageListenerImpl implements CustomerMessageListener {

    private final CustomerRepository repository;
    private final OrderDataMapper mapper;

    @Override
    @Transactional
    public void customerCreated(CustomerModel customerModel) {
        Customer saved = repository.save(mapper.toCustomer(customerModel));
        if (saved == null) {
            String errorMessage = String.format("Could not save customer [%s]", customerModel.getId());
            log.error(errorMessage);
            throw new OrderDomainException(errorMessage);
        }
        log.info("Customer [{}] has been saved", customerModel.getId());
    }
}
