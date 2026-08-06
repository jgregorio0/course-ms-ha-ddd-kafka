package dev.jgregorio.course.order.ai.config.interpreter;

import lombok.AllArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

@AllArgsConstructor
public class AIOrderNoteInterpreter {

    @Qualifier("anthropicChatClient")
    private final ChatClient chatClient;

    @Value("classpath:/templates/order-interpreter-prompt.st")
    private final Resource prompt;

    @Value("order-service.ai.interpreter.max-attempts")
    private final int maxAttempts;



}
