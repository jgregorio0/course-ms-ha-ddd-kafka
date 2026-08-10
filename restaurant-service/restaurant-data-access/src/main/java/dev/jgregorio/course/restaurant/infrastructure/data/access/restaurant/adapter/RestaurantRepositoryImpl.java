package dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.adapter;


import dev.jgregorio.course.data.access.restaurant.entity.RestaurantEntity;
import dev.jgregorio.course.data.access.restaurant.repository.RestaurantJpaRepository;
import dev.jgregorio.course.restaurant.domain.application.port.out.repository.RestaurantRepository;
import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.mapper.RestaurantDataAccessMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@AllArgsConstructor
public class RestaurantRepositoryImpl implements RestaurantRepository {

    private final RestaurantJpaRepository repository;
    private final RestaurantDataAccessMapper mapper;

    @Override
    public Optional<Restaurant> findByRestaurant(Restaurant restaurant) {
        List<UUID> products = mapper.restaurantToRestaurantProducts(restaurant);
        Optional<List<RestaurantEntity>> entities = repository
                .findByRestaurantIdAndProductIdIn(restaurant.getId().getValue(), products);
        return entities.map(mapper::restaurantEntityToRestaurant);
    }
}
