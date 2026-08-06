package dev.jgregorio.course.order.ai.config.interpreter;

import dev.jgregorio.course.common.domain.valueobject.OrderPreferences;
import dev.jgregorio.course.order.ai.config.exception.OrderInterpreterException;
import dev.jgregorio.course.order.service.domain.application.ports.out.ai.order.OrderNoteInterpreter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@AllArgsConstructor
public class AIOrderNoteInterpreter implements OrderNoteInterpreter {

    @Qualifier("anthropicChatClient")
    private final ChatClient chatClient;

    @Value("classpath:/templates/order-interpreter-prompt.st")
    private final Resource prompt;

    @Value("classpath:/templates/order-interpreter-system-prompt.st")
    private final Resource systemPrompt;

    @Value("order-service.ai.interpreter.max-attempts")
    private final int maxAttempts;


    @Override
    public OrderPreferences interpret(String orderNotes) {
        OrderInterpreterException lastException = null;
        PromptTemplate promptTemplate = new PromptTemplate(prompt);
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            try {
                String retryWarning = getRetryWarning(attempt);
                OrderPreferences orderPreferences = callInterpret(orderNotes, retryWarning);
                log.info("Returning order preference ofr order notes [{}]", orderNotes);
                return orderPreferences;
            } catch (Exception e) {
                log.warn("Error in Order Interpreter AI response", e);
                lastException = new OrderInterpreterException("Error in Order Interpreter AI response", e);
            }
        }
        throw lastException;
    }

    private String getRetryWarning(int attempt) {
        return attempt == 0
                ? ""
                : """
                IMPORTAT:
                Previous attempt %d produces an invalid response that could not be parsed into OrderPreferences structure.
                
                Remaining attempts: %d
                
                Return ONLY valid structured output matching the required schema.
                Do NOT include explanations, markdown, reasoning, controversial text, or extra content.
                """.formatted(attempt, maxAttempts - attempt);
    }

    @Nullable
    private OrderPreferences callInterpret(String orderNotes, String retryWarning) {
        PromptTemplate promptTemplate = new PromptTemplate(prompt);
        Prompt prompt = promptTemplate.create(Map.of("orderNotes", orderNotes, "retryWarning", retryWarning));
        return chatClient.prompt(prompt)
                .system(systemPrompt)
                .call()
                .entity(OrderPreferences.class);
    }
}
