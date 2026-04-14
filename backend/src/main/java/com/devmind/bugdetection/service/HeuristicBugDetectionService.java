package com.devmind.bugdetection.service;

import com.devmind.ai.service.AiStructuredOutputService;
import com.devmind.bugdetection.dto.BugDetectionRequest;
import com.devmind.bugdetection.dto.BugDetectionResponse;
import com.devmind.bugdetection.dto.BugIssue;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HeuristicBugDetectionService implements BugDetectionService {

    private final AiStructuredOutputService aiStructuredOutputService;

    public HeuristicBugDetectionService(AiStructuredOutputService aiStructuredOutputService) {
        this.aiStructuredOutputService = aiStructuredOutputService;
    }

    @Override
    public BugDetectionResponse analyze(BugDetectionRequest request) {
        Optional<BugDetectionResponse> aiResponse = aiStructuredOutputService.generateJson(
                buildSystemPrompt(),
                buildUserPrompt(request),
                BugDetectionResponse.class
        );

        if (aiResponse.isPresent()) {
            BugDetectionResponse parsed = aiResponse.get();
            List<BugIssue> issues = parsed.issues() == null ? List.of() : parsed.issues();
            String correctedCode = parsed.correctedCode();

            if (correctedCode == null || correctedCode.isBlank()) {
                correctedCode = request.code();
            }

            return new BugDetectionResponse(issues, correctedCode);
        }

        return heuristicAnalyze(request);
    }

    private BugDetectionResponse heuristicAnalyze(BugDetectionRequest request) {
        List<BugIssue> issues = new ArrayList<>();
        String code = request.code();
        String[] lines = code.split("\\R", -1);

        int openBraces = 0;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            openBraces += countChar(line, '{');
            openBraces -= countChar(line, '}');

            String trimmed = line.trim();
            if (trimmed.contains("==") && trimmed.contains("\"")) {
                issues.add(new BugIssue(
                        "Logical",
                        "Medium",
                        "String comparison with '==' detected. Use .equals() for value comparison.",
                        i + 1
                ));
            }

            if (trimmed.startsWith("while (true)") || trimmed.contains("while(true)")) {
                issues.add(new BugIssue(
                        "Runtime",
                        "High",
                        "Potential infinite loop detected. Ensure a valid break condition exists.",
                        i + 1
                ));
            }

            if (looksLikeMissingSemicolon(trimmed)) {
                issues.add(new BugIssue(
                        "Syntax",
                        "Low",
                        "Possible missing semicolon.",
                        i + 1
                ));
            }
        }

        String correctedCode = code;
        if (openBraces > 0) {
            issues.add(new BugIssue(
                    "Syntax",
                    "High",
                    "Unbalanced braces detected. Added missing closing brace(s).",
                    null
            ));

            StringBuilder builder = new StringBuilder(code);
            builder.append(System.lineSeparator());
            for (int i = 0; i < openBraces; i++) {
                builder.append('}').append(System.lineSeparator());
            }
            correctedCode = builder.toString();
        } else if (openBraces < 0) {
            issues.add(new BugIssue(
                    "Syntax",
                    "High",
                    "More closing braces than opening braces detected.",
                    null
            ));
        }

        return new BugDetectionResponse(issues, correctedCode);
    }

    private String buildSystemPrompt() {
        return "You are DevMind bug detection engine. "
                + "Analyze Java code for syntax, logical, runtime, and performance issues. "
                + "Return strict JSON only with this shape: "
                + "{\"issues\":[{\"type\":\"Syntax|Logical|Runtime|Performance\",\"severity\":\"Low|Medium|High\",\"message\":\"...\",\"line\":1}],"
                + "\"correctedCode\":\"full corrected source code\"}. "
                + "Do not include markdown fences.";
    }

    private String buildUserPrompt(BugDetectionRequest request) {
        return "Language: " + (request.language() == null ? "java" : request.language())
                + "\nCode to analyze:\n" + request.code();
    }

    private int countChar(String line, char target) {
        int count = 0;
        for (char ch : line.toCharArray()) {
            if (ch == target) {
                count++;
            }
        }
        return count;
    }

    private boolean looksLikeMissingSemicolon(String trimmedLine) {
        if (trimmedLine.isBlank() || trimmedLine.startsWith("//") || trimmedLine.startsWith("*")) {
            return false;
        }

        if (trimmedLine.endsWith(";") || trimmedLine.endsWith("{") || trimmedLine.endsWith("}")
                || trimmedLine.endsWith(":") || trimmedLine.endsWith(",") || trimmedLine.endsWith(")")) {
            return false;
        }

        return trimmedLine.startsWith("return ")
                || trimmedLine.startsWith("int ")
                || trimmedLine.startsWith("long ")
                || trimmedLine.startsWith("double ")
                || trimmedLine.startsWith("float ")
                || trimmedLine.startsWith("String ")
                || trimmedLine.contains("=");
    }
}
