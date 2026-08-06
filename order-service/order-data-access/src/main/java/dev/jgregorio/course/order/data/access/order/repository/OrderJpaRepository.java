package dev.jgregorio.course.order.data.access.order.repository;

import dev.jgregorio.course.order.data.access.order.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {


    Optional<OrderEntity> findByTrackingId(UUID trackingId);
}
