package dev.jgregorio.course.order.data.access.restaurant.entity;

import lombok.*;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RestaurantEntityId {

    @EqualsAndHashCode.Include
    private UUID restaurantId;
    @EqualsAndHashCode.Include
    private UUID productId;
}
