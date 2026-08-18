package dev.jgregorio.course.common.messaging;

public enum DebeziumOp {
    CREATE("c"),
    UPDATED("u"),
    DELETE("d");

    private String value;

    DebeziumOp(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
