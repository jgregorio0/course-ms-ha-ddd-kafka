package dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.mapper;

import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.common.domain.valueobject.ProductId;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.data.access.restaurant.entity.RestaurantEntity;
import dev.jgregorio.course.data.access.restaurant.exception.RestaurantDataAccessException;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderDetail;
import dev.jgregorio.course.restaurant.domain.core.entity.Product;
import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.domain.core.valueobject.OrderApprovalId;
import dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.entity.OrderApprovalEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RestaurantDataAccessMapper {

    public List<UUID> restaurantToRestaurantProducts(Restaurant restaurant) {
        return restaurant.getOrderDetail().getProducts().stream()
                .map(product -> product.getId().getValue())
                .collect(Collectors.toList());
    }

    public Restaurant restaurantEntityToRestaurant(List<RestaurantEntity> restaurantEntities) {
        RestaurantEntity restaurantEntity =
                restaurantEntities.stream().findFirst().orElseThrow(() ->
                        new RestaurantDataAccessException("No restaurants found!"));

        List<Product> restaurantProducts = restaurantEntities.stream().map(entity ->
                        Product.builder()
                                .id(new ProductId(entity.getProductId()))
                                .name(entity.getProductName())
                                .price(new Money(entity.getProductPrice()))
                                .available(entity.getProductAvailable())
                                .build())
                .collect(Collectors.toList());

        return Restaurant.builder()
                .id(new RestaurantId(restaurantEntity.getRestaurantId()))
                .orderDetail(OrderDetail.builder()
                        .products(restaurantProducts)
                        .build())
                .active(restaurantEntity.getRestaurantActive())
                .build();
    }

    public OrderApprovalEntity orderApprovalToOrderApprovalEntity(OrderApproval orderApproval) {
        return OrderApprovalEntity.builder()
                .id(orderApproval.getId().getValue())
                .restaurantId(orderApproval.getId().getValue())
                .orderId(orderApproval.getOrderId().getValue())
                .status(orderApproval.getStatus())
                .build();
    }

    public OrderApproval orderApprovalEntityToOrderApproval(OrderApprovalEntity orderApprovalEntity) {
        return OrderApproval.builder()
                .id(new OrderApprovalId(orderApprovalEntity.getId()))
                .restaurantId(new RestaurantId(orderApprovalEntity.getRestaurantId()))
                .orderId(new OrderId(orderApprovalEntity.getOrderId()))
                .status(orderApprovalEntity.getStatus())
                .build();
    }

}
