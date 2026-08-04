package dev.jgregorio.course.order.service.domain.application.ports.out.repository;

import dev.jgregorio.course.order.service.domain.core.domain.entity.Restaurant;

import java.util.Optional;

public interface RestaurantRepository {

    Optional<Restaurant> findByRestaurantInformation(Restaurant restaurant);
}
