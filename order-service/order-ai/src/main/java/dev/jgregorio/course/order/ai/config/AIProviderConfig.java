package dev.jgregorio.course.order.ai.config;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIProviderConfig {

    @Bean("orderNoteInterpreterChatClient")
    @ConditionalOnProperty(prefix = "order-service.ai", name = "provider", havingValue = "anthropic", matchIfMissing = true)
    ChatClient anthropicChatClient(AnthropicChatModel model) {
        return ChatClient.builder(model).build();
    }

    @Bean("orderNoteInterpreterChatClient")
    @ConditionalOnProperty(prefix = "order-service.ai", name = "provider", havingValue = "ollama")
    ChatClient ollamaChatClient(OllamaChatModel model) {
        return ChatClient.builder(model).build();
    }

}
