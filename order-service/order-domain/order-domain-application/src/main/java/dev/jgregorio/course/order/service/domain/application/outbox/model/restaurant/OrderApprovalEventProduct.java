package dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class OrderApprovalEventProduct {
    @JsonProperty
    private String id;
    @JsonProperty
    private int quantity;
}
