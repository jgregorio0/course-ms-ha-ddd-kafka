package dev.jgregorio.course.common.domain.event;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class EmptyEvent implements DomainEvent<Void> {

    public static final EmptyEvent INSTANCE = new EmptyEvent();

    @Override
    public void fire() {
        // Empty event do nothing on fire
    }
}
