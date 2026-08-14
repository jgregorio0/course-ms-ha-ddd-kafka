package dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.customer;

import dev.jgregorio.course.order.service.domain.application.dto.message.CustomerModel;

public interface CustomerMessageListener {

    void customerCreated(CustomerModel customerModel);
}
