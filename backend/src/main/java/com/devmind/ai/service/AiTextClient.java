package com.devmind.ai.service;

import java.util.Optional;

public interface AiTextClient {

    boolean isConfigured();

    Optional<String> generateText(String systemPrompt, String userPrompt);

    String providerName();

    String modelName();
}
