package com.devmind.ai.service;

import com.devmind.ai.config.DevMindAiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProviderAiTextClient implements AiTextClient {

    private final DevMindAiProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient.Builder restClientBuilder;

    public ProviderAiTextClient(DevMindAiProperties properties,
                                ObjectMapper objectMapper,
                                RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClientBuilder = restClientBuilder;
    }

    @Override
    public boolean isConfigured() {
        return properties.getApiKey() != null
                && !properties.getApiKey().isBlank()
                && properties.getBaseUrl() != null
                && !properties.getBaseUrl().isBlank()
                && properties.getModel() != null
                && !properties.getModel().isBlank();
    }

    @Override
    public Optional<String> generateText(String systemPrompt, String userPrompt) {
        if (!isConfigured()) {
            return Optional.empty();
        }

        try {
            if ("huggingface".equalsIgnoreCase(providerName())) {
                return callHuggingFace(systemPrompt, userPrompt);
            }
            return callOpenAiCompatible(systemPrompt, userPrompt);
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    @Override
    public String providerName() {
        return properties.getProvider() == null ? "openai" : properties.getProvider().trim().toLowerCase();
    }

    @Override
    public String modelName() {
        return properties.getModel();
    }

    private Optional<String> callOpenAiCompatible(String systemPrompt, String userPrompt) throws Exception {
        RestClient client = restClientBuilder.baseUrl(properties.getBaseUrl()).build();

        Map<String, Object> payload = Map.of(
                "model", properties.getModel(),
                "temperature", properties.getTemperature(),
                "max_tokens", properties.getMaxTokens(),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        String raw = client.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(String.class);

        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        JsonNode root = objectMapper.readTree(raw);
        String content = root.path("choices").path(0).path("message").path("content").asText(null);

        if (content == null || content.isBlank()) {
            content = root.path("choices").path(0).path("text").asText(null);
        }

        if (content == null || content.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(content.trim());
    }

    private Optional<String> callHuggingFace(String systemPrompt, String userPrompt) throws Exception {
        RestClient client = restClientBuilder.baseUrl(properties.getBaseUrl()).build();

        String prompt = "System:\n" + systemPrompt + "\n\nUser:\n" + userPrompt;
        Map<String, Object> payload = Map.of(
                "inputs", prompt,
                "parameters", Map.of(
                        "max_new_tokens", properties.getMaxTokens(),
                        "temperature", properties.getTemperature(),
                        "return_full_text", false
                )
        );

        String endpoint = properties.getBaseUrl().contains("/models/") ? "" : "/models/" + properties.getModel();

        String raw = client.post()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(String.class);

        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        JsonNode root = objectMapper.readTree(raw);

        if (root.isArray() && !root.isEmpty()) {
            JsonNode first = root.get(0);
            String text = first.path("generated_text").asText(null);
            if (text == null || text.isBlank()) {
                text = first.path("text").asText(null);
            }
            if (text != null && !text.isBlank()) {
                return Optional.of(text.trim());
            }
        }

        if (root.isObject()) {
            String text = root.path("generated_text").asText(null);
            if (text != null && !text.isBlank()) {
                return Optional.of(text.trim());
            }
        }

        return Optional.empty();
    }
}
