package com.devmind.quality.service;

import com.devmind.ai.service.AiStructuredOutputService;
import com.devmind.quality.dto.CodeQualityRequest;
import com.devmind.quality.dto.CodeQualityResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HeuristicCodeQualityService implements CodeQualityService {

    private final AiStructuredOutputService aiStructuredOutputService;

    public HeuristicCodeQualityService(AiStructuredOutputService aiStructuredOutputService) {
        this.aiStructuredOutputService = aiStructuredOutputService;
    }

    @Override
    public CodeQualityResponse analyze(CodeQualityRequest request) {
        Optional<CodeQualityResponse> aiResponse = aiStructuredOutputService.generateJson(
                buildSystemPrompt(),
                buildUserPrompt(request),
                CodeQualityResponse.class
        );

        if (aiResponse.isPresent()) {
            return sanitizeAiResponse(aiResponse.get());
        }

        return heuristicAnalyze(request);
    }

    private CodeQualityResponse heuristicAnalyze(CodeQualityRequest request) {
        String code = request.code();
        int readability = 6;
        int efficiency = 6;
        int maintainability = 6;
        List<String> suggestions = new ArrayList<>();

        int lines = code.split("\\R").length;
        int methodCount = countOccurrences(code, "(") - countOccurrences(code, "if (") - countOccurrences(code, "for (")
                - countOccurrences(code, "while (") - countOccurrences(code, "switch (");

        if (lines > 150) {
            maintainability -= 2;
            suggestions.add("Large file detected. Split responsibilities into smaller classes/services.");
        }

        if (!code.contains("//") && !code.contains("/*")) {
            readability -= 1;
            suggestions.add("Add concise comments for non-obvious logic blocks.");
        }

        if (countOccurrences(code, "for (") > 1 && countOccurrences(code, "for (") + countOccurrences(code, "while (") > 2) {
            efficiency -= 2;
            suggestions.add("Multiple loops detected. Evaluate opportunities for caching or precomputed maps.");
        }

        if (code.contains("System.out.println")) {
            maintainability -= 1;
            suggestions.add("Replace System.out.println with a logging framework for production readiness.");
        }

        if (methodCount > 15) {
            maintainability -= 1;
            suggestions.add("High method density detected. Group related behavior into dedicated components.");
        }

        readability = clampScore(readability);
        efficiency = clampScore(efficiency);
        maintainability = clampScore(maintainability);

        if (suggestions.isEmpty()) {
            suggestions.add("Code quality looks good for this heuristic stage.");
        }

        return new CodeQualityResponse(readability, efficiency, maintainability, suggestions);
    }

    private String buildSystemPrompt() {
        return "You are DevMind code quality analyzer. "
                + "Assess readability, efficiency, and maintainability scores from 0 to 10 and provide actionable suggestions. "
                + "Return strict JSON only in this shape: "
                + "{\"readability\":7,\"efficiency\":6,\"maintainability\":8,\"improvementSuggestions\":[\"...\"]}. "
                + "Do not include markdown fences.";
    }

    private String buildUserPrompt(CodeQualityRequest request) {
        return "Analyze the following Java code:\n" + request.code();
    }

    private CodeQualityResponse sanitizeAiResponse(CodeQualityResponse aiResponse) {
        int readability = clampScore(aiResponse.readability());
        int efficiency = clampScore(aiResponse.efficiency());
        int maintainability = clampScore(aiResponse.maintainability());
        List<String> suggestions = aiResponse.improvementSuggestions() == null || aiResponse.improvementSuggestions().isEmpty()
                ? List.of("AI analysis completed with no additional suggestions.")
                : aiResponse.improvementSuggestions();

        return new CodeQualityResponse(readability, efficiency, maintainability, suggestions);
    }

    private int countOccurrences(String source, String token) {
        int count = 0;
        int index = 0;
        while ((index = source.indexOf(token, index)) != -1) {
            count++;
            index += token.length();
        }
        return count;
    }

    private int clampScore(int value) {
        if (value < 0) {
            return 0;
        }
        return Math.min(value, 10);
    }
}
