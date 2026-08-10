package dev.jgregorio.course.common.domain;

import java.time.ZoneId;

public class DomainConstants {
    private DomainConstants() {
        throw new IllegalStateException("Constants class");
    }

    public static final ZoneId UTC_ZONE = ZoneId.of("UTC");
}
