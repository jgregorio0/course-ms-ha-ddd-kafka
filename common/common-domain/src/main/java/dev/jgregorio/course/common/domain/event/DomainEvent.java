package dev.jgregorio.course.common.domain.event;

public interface DomainEvent<T> {
    void fire();
}
