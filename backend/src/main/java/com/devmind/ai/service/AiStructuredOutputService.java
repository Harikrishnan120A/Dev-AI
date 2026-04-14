package com.devmind.ai.service;

import java.util.Optional;

public interface AiStructuredOutputService {

    Optional<String> generateText(String systemPrompt, String userPrompt);

    <T> Optional<T> generateJson(String systemPrompt, String userPrompt, Class<T> targetType);

    boolean isConfigured();

    String providerName();

    String modelName();
}
