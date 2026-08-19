package dev.jgregorio.course.payment.application.ports.out.repository;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.payment.entity.CreditEntry;

import java.util.Optional;

public interface CreditEntryRepository {

    CreditEntry save(CreditEntry creditEntry);

    Optional<CreditEntry> findByCustomerId(CustomerId customerId);

    void detach(CreditEntry creditEntry);
}
