package dev.jgregorio.course.common.domain.event;

public interface DomainEventPublisher<T extends DomainEvent> {

    void publish(T event);
}
