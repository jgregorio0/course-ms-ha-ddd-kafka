package dev.jgregorio.course.order.service.domain.application.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class CustomerModel {

    private final String id;
    private final String username;
    private final String fistName;
    private final String lastName;

}
