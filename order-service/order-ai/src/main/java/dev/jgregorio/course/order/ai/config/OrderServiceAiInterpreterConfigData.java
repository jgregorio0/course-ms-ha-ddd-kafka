package dev.jgregorio.course.order.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "order-service.ai.interpreter")
public class OrderServiceAiInterpreterConfigData {

    private int maxAttempts;

    private String promptTemplate;

    private String systemPromptTemplate;
}
