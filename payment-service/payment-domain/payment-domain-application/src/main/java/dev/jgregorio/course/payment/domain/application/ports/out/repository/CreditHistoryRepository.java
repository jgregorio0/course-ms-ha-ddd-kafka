package dev.jgregorio.course.payment.domain.application.ports.out.repository;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.payment.domain.entity.CreditHistory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreditHistoryRepository {

    CreditHistory save(CreditHistory creditHistory);

    Optional<List<CreditHistory>> findByCustomerId(CustomerId customerId);
}
