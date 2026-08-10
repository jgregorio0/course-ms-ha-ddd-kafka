package dev.jgregorio.course.order.ai.config.interpreter;

import dev.jgregorio.course.common.domain.valueobject.OrderPreferences;
import dev.jgregorio.course.order.ai.config.OrderServiceAiInterpreterConfigData;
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
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@AllArgsConstructor
public class AIOrderNoteInterpreter implements OrderNoteInterpreter {

    @Qualifier("anthropicChatClient")
    private final ChatClient chatClient;
    private final OrderServiceAiInterpreterConfigData configData;
    private final ResourceLoader resourceLoader;

    @Value("classpath:/templates/order-interpreter-prompt.st")
    private final Resource prompt;

    @Override
    public OrderPreferences interpret(String orderNotes) {
        OrderInterpreterException lastException = null;
        PromptTemplate promptTemplate = new PromptTemplate(resourceLoader.getResource(configData.getPromptTemplate()));
        Resource systemPromptTemplate = resourceLoader.getResource(configData.getSystemPromptTemplate());
        for (int attempt = 0; attempt < configData.getMaxAttempts(); attempt++) {
            try {
                String retryWarning = getRetryWarning(attempt);
                OrderPreferences orderPreferences = callInterpret(promptTemplate, systemPromptTemplate, orderNotes, retryWarning);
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
                """.formatted(attempt, configData.getMaxAttempts() - attempt);
    }

    @Nullable
    private OrderPreferences callInterpret(PromptTemplate promptTemplate, Resource systemPromptTemplate, String orderNotes, String retryWarning) {
        Prompt prompt = promptTemplate.create(Map.of("orderNotes", orderNotes, "retryWarning", retryWarning));
        return chatClient.prompt(prompt)
                .system(systemPromptTemplate)
                .call()
                .entity(OrderPreferences.class);
    }
}
