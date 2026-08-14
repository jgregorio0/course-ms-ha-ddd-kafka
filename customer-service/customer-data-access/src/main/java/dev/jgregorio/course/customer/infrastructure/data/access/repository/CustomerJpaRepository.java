package dev.jgregorio.course.customer.infrastructure.data.access.repository;

import dev.jgregorio.course.customer.infrastructure.data.access.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, UUID> {


}
