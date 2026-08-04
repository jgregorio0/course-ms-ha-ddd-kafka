package dev.jgregorio.course.order.service.domain.application.ports.in.service;

import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderCommand;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderResponse;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderQuery;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderResponse;
import jakarta.validation.Valid;

public interface OrderApplicationService {

    CreateOrderResponse create(@Valid CreateOrderCommand command);

    TrackOrderResponse track(@Valid TrackOrderQuery query);
}
