package dev.jgregorio.course.order.data.access.restaurant.adapter;

import dev.jgregorio.course.order.data.access.restaurant.mapper.RestaurantDataAccessMapper;
import dev.jgregorio.course.order.data.access.restaurant.repository.RestaurantJpaRepository;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.RestaurantRepository;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Restaurant;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class RestaurantRepositoryAdapter implements RestaurantRepository {

    private final RestaurantJpaRepository repository;
    private final RestaurantDataAccessMapper mapper;

    @Override
    public Optional<Restaurant> findByRestaurant(Restaurant restaurant) {
        return repository.findByRestaurantIdAndProductIdIn(
                        restaurant.getId().getValue(),
                        mapper.restaurantToRestaurantProducts(restaurant))
                .map(mapper::restaurantEntityToRestaurant);
    }
}
