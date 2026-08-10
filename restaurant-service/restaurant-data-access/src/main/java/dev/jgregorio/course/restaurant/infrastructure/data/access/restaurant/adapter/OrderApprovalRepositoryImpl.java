package dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.adapter;


import dev.jgregorio.course.data.access.restaurant.repository.RestaurantJpaRepository;
import dev.jgregorio.course.restaurant.domain.application.port.out.repository.OrderApprovalRepository;
import dev.jgregorio.course.restaurant.domain.application.port.out.repository.RestaurantRepository;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;
import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.mapper.RestaurantDataAccessMapper;
import dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.repository.OrderApprovalJpaRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class OrderApprovalRepositoryImpl implements OrderApprovalRepository {

    private final OrderApprovalJpaRepository repository;
    private final RestaurantDataAccessMapper mapper;

    @Override
    public OrderApproval save(OrderApproval orderApproval) {
        return mapper.orderApprovalEntityToOrderApproval(
                repository.save(
                        mapper.orderApprovalToOrderApprovalEntity(orderApproval)));
    }
}
