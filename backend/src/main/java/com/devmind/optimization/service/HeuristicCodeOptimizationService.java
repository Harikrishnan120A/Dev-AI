package com.devmind.optimization.service;

import com.devmind.ai.service.AiStructuredOutputService;
import com.devmind.optimization.dto.CodeOptimizationRequest;
import com.devmind.optimization.dto.CodeOptimizationResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HeuristicCodeOptimizationService implements CodeOptimizationService {

    private final AiStructuredOutputService aiStructuredOutputService;

    public HeuristicCodeOptimizationService(AiStructuredOutputService aiStructuredOutputService) {
        this.aiStructuredOutputService = aiStructuredOutputService;
    }

    @Override
    public CodeOptimizationResponse optimize(CodeOptimizationRequest request) {
        Optional<CodeOptimizationResponse> aiResponse = aiStructuredOutputService.generateJson(
                buildSystemPrompt(),
                buildUserPrompt(request),
                CodeOptimizationResponse.class
        );

        if (aiResponse.isPresent()) {
            return sanitizeAiResponse(aiResponse.get(), request.code());
        }

        return heuristicOptimize(request);
    }

    private CodeOptimizationResponse heuristicOptimize(CodeOptimizationRequest request) {
        String code = request.code();
        String optimizedCode = code;
        List<String> suggestions = new ArrayList<>();

        String complexityBefore = estimateComplexity(code);
        String complexityAfter = complexityBefore;

        if (containsNestedLoops(code)) {
            suggestions.add("Nested loops detected: consider HashMap/HashSet for lookup-heavy logic.");
            complexityAfter = "Potentially reducible from O(n^2) to O(n) for lookup workflows";
        }

        if (usesStringConcatenationInLoop(code)) {
            suggestions.add("Repeated String concatenation in loops detected: use StringBuilder for better performance.");
            optimizedCode = optimizeStringBuilderPattern(optimizedCode);
            complexityAfter = "Same Big-O, but lower constant-time overhead in string building";
        }

        if (code.contains("System.out.println")) {
            suggestions.add("For production code, replace System.out.println with structured logging.");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("No critical optimization issue found. Code is already clean for this heuristic pass.");
        }

        return new CodeOptimizationResponse(optimizedCode, suggestions, complexityBefore, complexityAfter);
    }

    private String buildSystemPrompt() {
    return "You are DevMind optimization engine. "
        + "Analyze and optimize the given Java code. "
        + "Return strict JSON only in this shape: "
        + "{\"optimizedCode\":\"...\",\"suggestions\":[\"...\"],"
        + "\"estimatedComplexityBefore\":\"...\",\"estimatedComplexityAfter\":\"...\"}. "
        + "Do not include markdown fences.";
    }

    private String buildUserPrompt(CodeOptimizationRequest request) {
    String goal = (request.goal() == null || request.goal().isBlank())
        ? "Improve both readability and performance"
        : request.goal();
    return "Optimization goal: " + goal + "\nCode:\n" + request.code();
    }

    private CodeOptimizationResponse sanitizeAiResponse(CodeOptimizationResponse aiResponse, String originalCode) {
    String optimizedCode = (aiResponse.optimizedCode() == null || aiResponse.optimizedCode().isBlank())
        ? originalCode
        : aiResponse.optimizedCode();

    List<String> suggestions = aiResponse.suggestions() == null || aiResponse.suggestions().isEmpty()
        ? List.of("AI optimization completed without additional suggestions.")
        : aiResponse.suggestions();

    String before = aiResponse.estimatedComplexityBefore() == null || aiResponse.estimatedComplexityBefore().isBlank()
        ? "Unknown"
        : aiResponse.estimatedComplexityBefore();

    String after = aiResponse.estimatedComplexityAfter() == null || aiResponse.estimatedComplexityAfter().isBlank()
        ? "Unknown"
        : aiResponse.estimatedComplexityAfter();

    return new CodeOptimizationResponse(optimizedCode, suggestions, before, after);
    }

    private String estimateComplexity(String code) {
        int forCount = countOccurrences(code, "for (") + countOccurrences(code, "for(");
        int whileCount = countOccurrences(code, "while (") + countOccurrences(code, "while(");
        int loopCount = forCount + whileCount;

        if (loopCount == 0) {
            return "O(1) to O(log n) depending on called APIs";
        }
        if (containsNestedLoops(code)) {
            return "O(n^2) or higher due to nested loop patterns";
        }
        return "O(n) for single-pass loop patterns";
    }

    private boolean containsNestedLoops(String code) {
        String compact = code.replace("\r", "");
        int forLoops = countOccurrences(compact, "for (") + countOccurrences(compact, "for(");
        int whileLoops = countOccurrences(compact, "while (") + countOccurrences(compact, "while(");
        return forLoops > 1 || whileLoops > 1 || (forLoops >= 1 && whileLoops >= 1);
    }

    private boolean usesStringConcatenationInLoop(String code) {
        return (code.contains("for (") || code.contains("while (")) && code.contains("+=");
    }

    private String optimizeStringBuilderPattern(String code) {
        // Keep fallback deterministic: only report optimization hints, do not mutate user code.
        return code;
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
}
