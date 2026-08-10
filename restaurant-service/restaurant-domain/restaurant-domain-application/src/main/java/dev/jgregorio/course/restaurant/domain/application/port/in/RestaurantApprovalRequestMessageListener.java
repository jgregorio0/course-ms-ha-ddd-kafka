package dev.jgregorio.course.restaurant.domain.application.port.in;

import dev.jgregorio.course.restaurant.domain.application.dto.RestaurantApprovalRequest;

public interface RestaurantApprovalRequestMessageListener {

    void approve(RestaurantApprovalRequest request);
}
