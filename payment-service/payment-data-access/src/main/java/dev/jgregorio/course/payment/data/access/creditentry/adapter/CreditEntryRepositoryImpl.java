package dev.jgregorio.course.payment.data.access.creditentry.adapter;


import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.payment.data.access.creditentry.mapper.CreditEntryDataAccessMapper;
import dev.jgregorio.course.payment.data.access.creditentry.repository.CreditEntryJpaRepository;
import dev.jgregorio.course.payment.domain.application.ports.out.repository.CreditEntryRepository;
import dev.jgregorio.course.payment.domain.entity.CreditEntry;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class CreditEntryRepositoryImpl implements CreditEntryRepository {

    private final CreditEntryJpaRepository creditEntryJpaRepository;
    private final CreditEntryDataAccessMapper creditEntryDataAccessMapper;

    @Override
    public CreditEntry save(CreditEntry creditEntry) {
        return creditEntryDataAccessMapper
                .creditEntryEntityToCreditEntry(creditEntryJpaRepository
                        .save(creditEntryDataAccessMapper.creditEntryToCreditEntryEntity(creditEntry)));
    }

    @Override
    public Optional<CreditEntry> findByCustomerId(CustomerId customerId) {
        return creditEntryJpaRepository
                .findByCustomerId(customerId.getValue())
                .map(creditEntryDataAccessMapper::creditEntryEntityToCreditEntry);
    }
}
