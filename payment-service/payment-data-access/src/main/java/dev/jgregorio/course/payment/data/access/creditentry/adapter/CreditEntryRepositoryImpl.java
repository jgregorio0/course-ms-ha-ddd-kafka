package dev.jgregorio.course.payment.data.access.creditentry.adapter;


import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.payment.application.ports.out.repository.CreditEntryRepository;
import dev.jgregorio.course.payment.data.access.creditentry.mapper.CreditEntryDataAccessMapper;
import dev.jgregorio.course.payment.data.access.creditentry.repository.CreditEntryJpaRepository;
import dev.jgregorio.course.payment.entity.CreditEntry;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class CreditEntryRepositoryImpl implements CreditEntryRepository {

    private final CreditEntryJpaRepository repository;
    private final CreditEntryDataAccessMapper mapper;
    private final EntityManager entityManager;

    @Override
    public CreditEntry save(CreditEntry creditEntry) {
        return mapper
                .creditEntryEntityToCreditEntry(repository
                        .save(mapper.creditEntryToCreditEntryEntity(creditEntry)));
    }

    @Override
    public Optional<CreditEntry> findByCustomerId(CustomerId customerId) {
        return repository
                .findByCustomerId(customerId.getValue())
                .map(mapper::creditEntryEntityToCreditEntry);
    }

    @Override
    public void detach(CreditEntry creditEntry) {
        entityManager.detach(creditEntry);
    }
}
