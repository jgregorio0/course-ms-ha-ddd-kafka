package dev.jgregorio.course.restaurant.domain.application.port.out.repository;

import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;

public interface OrderApprovalRepository {

    OrderApproval save(OrderApproval orderApproval);

}
