package dev.jgregorio.course.restaurant.domain.application;

import dev.jgregorio.course.restaurant.domain.application.dto.RestaurantApprovalRequest;
import dev.jgregorio.course.restaurant.domain.application.port.in.RestaurantApprovalRequestMessageListener;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovalEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class RestaurantApprovalListenerImpl implements RestaurantApprovalRequestMessageListener {

    private final RestaurantApprovalRequestHelper helper;

    @Override
    public void approve(RestaurantApprovalRequest request) {
        helper.persistOrderApproval(request);
        log.info("Order [{}] approval request has been processed");
    }
}
