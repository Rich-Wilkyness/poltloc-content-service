package com.poltloc.content_service.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "content.ai.fail-fast", havingValue = "true", matchIfMissing = true)
public class AiConfigValidator {

    @Value("${content.ai.provider:openai}")
    private String provider;

    @Value("${spring.ai.openai.api-key:}")
    private String openAiKey;

    @Value("${spring.ai.anthropic.api-key:}")
    private String anthropicKey;

    @PostConstruct
    public void validate() {
        if ("openai".equalsIgnoreCase(provider)) {
            require(openAiKey != null && !openAiKey.isBlank(),
                "Missing OpenAI API key. Set OPENAI_API_KEY or spring.ai.openai.api-key.");
        } else if ("anthropic".equalsIgnoreCase(provider)) {
            require(anthropicKey != null && !anthropicKey.isBlank(),
                "Missing Anthropic API key. Set ANTHROPIC_API_KEY or spring.ai.anthropic.api-key.");
        } else {
            throw new IllegalStateException("Unsupported AI provider: " + provider + " (expected 'openai' or 'anthropic')");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
