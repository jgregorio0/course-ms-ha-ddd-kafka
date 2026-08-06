package dev.jgregorio.course.order.data.access.order.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class OrderItemEntityId {

    private Long id;
    private OrderEntity order;
}
