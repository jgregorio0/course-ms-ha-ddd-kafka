package dev.jgregorio.course.restaurant.domain.application.port.out.repository;

import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;

import java.util.Optional;

public interface RestaurantRepository {

    Optional<Restaurant> findByRestaurant(Restaurant restaurant);

}
