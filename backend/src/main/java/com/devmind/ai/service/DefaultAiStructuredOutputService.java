package com.devmind.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DefaultAiStructuredOutputService implements AiStructuredOutputService {

    private final AiTextClient aiTextClient;
    private final ObjectMapper objectMapper;

    public DefaultAiStructuredOutputService(AiTextClient aiTextClient, ObjectMapper objectMapper) {
        this.aiTextClient = aiTextClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<String> generateText(String systemPrompt, String userPrompt) {
        return aiTextClient.generateText(systemPrompt, userPrompt);
    }

    @Override
    public <T> Optional<T> generateJson(String systemPrompt, String userPrompt, Class<T> targetType) {
        Optional<String> textOutput = aiTextClient.generateText(systemPrompt, userPrompt);
        if (textOutput.isEmpty()) {
            return Optional.empty();
        }

        String normalized = normalizeOutput(textOutput.get());

        try {
            return Optional.of(objectMapper.readValue(normalized, targetType));
        } catch (Exception ignored) {
            // If model adds prose around JSON, try extracting a JSON block.
        }

        String extracted = extractJsonObject(normalized);
        if (extracted == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(objectMapper.readValue(extracted, targetType));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    @Override
    public boolean isConfigured() {
        return aiTextClient.isConfigured();
    }

    @Override
    public String providerName() {
        return aiTextClient.providerName();
    }

    @Override
    public String modelName() {
        return aiTextClient.modelName();
    }

    private String normalizeOutput(String output) {
        String trimmed = output.trim();

        if (trimmed.startsWith("```")) {
            int firstLineBreak = trimmed.indexOf('\n');
            if (firstLineBreak > -1) {
                trimmed = trimmed.substring(firstLineBreak + 1);
            }
            int closingFence = trimmed.lastIndexOf("```");
            if (closingFence > -1) {
                trimmed = trimmed.substring(0, closingFence);
            }
            return trimmed.trim();
        }

        return trimmed;
    }

    private String extractJsonObject(String text) {
        int objectStart = text.indexOf('{');
        int arrayStart = text.indexOf('[');

        int start;
        char opening;
        char closing;

        if (objectStart == -1 && arrayStart == -1) {
            return null;
        }

        if (objectStart == -1 || (arrayStart != -1 && arrayStart < objectStart)) {
            start = arrayStart;
            opening = '[';
            closing = ']';
        } else {
            start = objectStart;
            opening = '{';
            closing = '}';
        }

        int depth = 0;
        boolean inString = false;
        boolean escaping = false;

        for (int i = start; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (escaping) {
                escaping = false;
                continue;
            }

            if (ch == '\\') {
                escaping = true;
                continue;
            }

            if (ch == '"') {
                inString = !inString;
                continue;
            }

            if (inString) {
                continue;
            }

            if (ch == opening) {
                depth++;
            } else if (ch == closing) {
                depth--;
                if (depth == 0) {
                    return text.substring(start, i + 1);
                }
            }
        }

        return null;
    }
}
