package dev.jgregorio.course.saga.order;

public final class SagaConstants {

    private SagaConstants() {
        throw new IllegalStateException("Constant class");
    }

    public static final String ORDER_SAGA_NAME = "OrderProcessingSaga";
}
