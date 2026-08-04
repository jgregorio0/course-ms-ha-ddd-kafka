package dev.jgregorio.course.order.service.domain.core.domain.entity;


import dev.jgregorio.course.common.domain.entity.AggregateRoot;
import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

@Builder
@AllArgsConstructor
public class Restaurant extends AggregateRoot<RestaurantId> {

    private final RestaurantId restaurantId;
    private final List<Product> products;
    private boolean active;

    public List<Product> getProducts() {
        return products;
    }

    public boolean isActive() {
        return active;
    }


}
