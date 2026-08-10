package dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.repository;

import dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.entity.OrderApprovalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderApprovalJpaRepository extends JpaRepository<OrderApprovalEntity, UUID> {
}
