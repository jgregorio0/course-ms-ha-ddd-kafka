package dev.jgregorio.course.order.service.application.rest;

import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderCommand;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderResponse;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderQuery;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderResponse;
import dev.jgregorio.course.order.service.domain.application.ports.in.service.OrderApplicationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(value = "/orders", produces = "application/vnd.api.v1+json")
@AllArgsConstructor
public class OrderController {

    private final OrderApplicationService service;

    @PostMapping
    public ResponseEntity<CreateOrderResponse> create(@Valid @RequestBody CreateOrderCommand command) {
        log.info("Creating order for customer [{}] at restaurant [{}]", command.getCustomerId(), command.getRestaurantId());
        CreateOrderResponse created = service.create(command);
        log.info("Order created with tracking id: {}", created.getOrderTrackingId());
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{trackingId}")
    public ResponseEntity<TrackOrderResponse> getOrder(@PathVariable UUID trackingId) {
        log.info("Getting order by tracking id [{}]", trackingId);
        TrackOrderResponse order = service.track(TrackOrderQuery.builder().orderTrackingId(trackingId).build());
        log.info("Order found by tracking id [{}]", trackingId);
        return ResponseEntity.ok(order);
    }
}
