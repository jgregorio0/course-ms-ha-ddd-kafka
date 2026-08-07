package dev.jgregorio.course.payment.domain.entity;

import dev.jgregorio.course.common.domain.entity.AggregateRoot;
import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.payment.domain.valueobject.CreditEntryId;
import lombok.Builder;
import lombok.Getter;

@Getter
public class CreditEntry extends AggregateRoot<CreditEntryId> {

    private final CustomerId customerId;
    private final Money totalCreditAmount;

    @Builder
    public CreditEntry(CreditEntryId creditEntryId, CustomerId customerId, Money totalCreditAmount) {
        super.setId(creditEntryId);
        this.customerId = customerId;
        this.totalCreditAmount = totalCreditAmount;
    }

    public void addCreditAmount(Money amount) {
        totalCreditAmount.add(amount);
    }

    public void subtractCreditAmount(Money amount) {
        totalCreditAmount.substruct(amount);
    }
}

