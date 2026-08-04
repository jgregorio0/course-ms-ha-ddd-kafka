package dev.jgregorio.course.order.service.domain.application.ports.out.ai.order;

import dev.jgregorio.course.common.domain.valueobject.OrderPreferences;

public interface OrderNoteInterpreter {

    OrderPreferences interpret(String orderNotes);
}
