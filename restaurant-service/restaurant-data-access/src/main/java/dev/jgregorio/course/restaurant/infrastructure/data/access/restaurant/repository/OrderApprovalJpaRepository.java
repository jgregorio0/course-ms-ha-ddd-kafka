package dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.repository;

import dev.jgregorio.course.restaurant.infrastructure.data.access.restaurant.entity.OrderApprovalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderApprovalJpaRepository extends JpaRepository<OrderApprovalEntity, UUID> {
}
