package dev.jgregorio.course.payment.domain.entity;

import dev.jgregorio.course.common.domain.entity.AggregateRoot;
import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.payment.domain.valueobject.CreditHistoryId;
import dev.jgregorio.course.payment.domain.valueobject.TransactionType;
import lombok.Builder;
import lombok.Getter;

@Getter
public class CreditHistory extends AggregateRoot<CreditHistoryId> {

    private final CustomerId customerId;
    private final Money amount;
    private final TransactionType type;

    @Builder
    public CreditHistory(CreditHistoryId creditHistoryId, CustomerId customerId, Money amount, TransactionType type) {
        setId(creditHistoryId);
        this.customerId = customerId;
        this.amount = amount;
        this.type = type;
    }
}

