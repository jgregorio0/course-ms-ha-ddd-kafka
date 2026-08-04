package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderCommand;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderResponse;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderQuery;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderResponse;
import dev.jgregorio.course.order.service.domain.application.ports.in.service.OrderApplicationService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Validated
@Service
@AllArgsConstructor
class OrderApplicationServiceImpl implements OrderApplicationService {

    private final OrderCreateCommandHandler orderCreateCommandHandler;
    private final OrderTrackCommandHandler orderTrackCommandHandler;

    @Override
    public CreateOrderResponse create(CreateOrderCommand command) {
        return orderCreateCommandHandler.create(command);
    }

    @Override
    public TrackOrderResponse track(TrackOrderQuery query) {
        return orderTrackCommandHandler.track(query);
    }
}
