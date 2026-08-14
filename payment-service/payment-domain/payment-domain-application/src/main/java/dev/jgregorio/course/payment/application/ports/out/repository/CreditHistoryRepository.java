package dev.jgregorio.course.payment.application.ports.out.repository;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.payment.entity.CreditHistory;

import java.util.List;
import java.util.Optional;

public interface CreditHistoryRepository {

    CreditHistory save(CreditHistory creditHistory);

    Optional<List<CreditHistory>> findByCustomerId(CustomerId customerId);
}
