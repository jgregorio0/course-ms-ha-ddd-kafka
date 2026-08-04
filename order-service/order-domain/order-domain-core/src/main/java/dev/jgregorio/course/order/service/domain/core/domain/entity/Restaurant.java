package dev.jgregorio.course.order.service.domain.core.domain.entity;


import dev.jgregorio.course.common.domain.entity.AggregateRoot;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import lombok.Getter;

import java.util.List;

@Getter
public class Restaurant extends AggregateRoot<RestaurantId> {

    private final List<Product> products;
    private boolean active;

    public Restaurant(RestaurantId id, List<Product> products) {
        super.setId(id);
        this.products = products;
    }

    public Restaurant(RestaurantId id, List<Product> products, boolean active) {
        super.setId(id);
        this.products = products;
        this.active = active;
    }
}
