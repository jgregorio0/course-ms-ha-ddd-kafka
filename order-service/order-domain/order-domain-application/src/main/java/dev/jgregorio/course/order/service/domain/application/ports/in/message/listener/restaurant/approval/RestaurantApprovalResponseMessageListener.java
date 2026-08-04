package dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.restaurant.approval;

import dev.jgregorio.course.order.service.domain.application.dto.message.RestaurantApprovalResponse;
import jakarta.validation.Valid;

public interface RestaurantApprovalResponseMessageListener {

    void approved(@Valid RestaurantApprovalResponse response);

    void rejected(@Valid RestaurantApprovalResponse response);
}
