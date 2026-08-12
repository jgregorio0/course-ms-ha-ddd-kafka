package dev.jgregorio.course.outbox;

public interface OutboxScheduler {

    void processOutboxMessage();
}
