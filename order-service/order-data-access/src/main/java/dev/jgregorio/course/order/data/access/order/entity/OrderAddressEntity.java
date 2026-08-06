package dev.jgregorio.course.order.data.access.order.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Table(name = "order_address")
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderAddressEntity {
    @Id
    @EqualsAndHashCode.Include
    private UUID id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "order_id")
    private OrderEntity order;

    private String street;
    private String city;
    private String postalCode;
}
