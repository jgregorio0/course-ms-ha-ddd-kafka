package dev.jgregorio.course.restaurant.domain.core.entity;

import dev.jgregorio.course.common.domain.entity.BaseEntity;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.ProductId;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Product extends BaseEntity<ProductId> {
    private String name;
    private Money price;
    private final int quantity;
    private boolean available;

    @Builder
    public Product(ProductId id, String name, Money price, int quantity, boolean available) {
        setId(id);
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.available = available;
    }

    public void updateWithConfirmedNamePriceAndAvailability(String name, Money price, boolean available) {
        this.name = name;
        this.price = price;
        this.available = available;
    }


}
