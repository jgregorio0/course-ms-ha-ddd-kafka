package dev.jgregorio.course.restaurant.domain.core;

import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovalEvent;

import java.util.List;

public interface RestaurantDomainService {

    OrderApprovalEvent approve(Restaurant restaurant,
                               List<String> failures);
}
