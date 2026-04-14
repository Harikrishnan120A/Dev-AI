package com.devmind.codegen.service;

import com.devmind.ai.service.AiStructuredOutputService;
import com.devmind.codegen.dto.CodeGenerationRequest;
import com.devmind.codegen.dto.CodeGenerationResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class TemplateCodeGenerationService implements CodeGenerationService {

    private final AiStructuredOutputService aiStructuredOutputService;

    public TemplateCodeGenerationService(AiStructuredOutputService aiStructuredOutputService) {
        this.aiStructuredOutputService = aiStructuredOutputService;
    }

    @Override
    public CodeGenerationResponse generateCode(CodeGenerationRequest request) {
        String language = normalizeLanguage(request.language());
        String description = request.problemDescription().toLowerCase(Locale.ROOT);

        List<String> notes = new ArrayList<>();
        notes.add("Uses OOP-friendly class and method structure.");
        notes.add("Readable naming and separation of concerns for easy extension.");

        Optional<String> aiCode = aiStructuredOutputService.generateText(
                buildSystemPrompt(language),
                buildUserPrompt(request)
        );

        if (aiCode.isPresent()) {
            notes.add("Generated through AI provider: " + aiStructuredOutputService.providerName()
                    + " (model: " + aiStructuredOutputService.modelName() + ")");
            return new CodeGenerationResponse(language, sanitizeCodeBlock(aiCode.get()), notes);
        }

        notes.add("AI provider unavailable or not configured. Returned template fallback.");
        if (!"java".equalsIgnoreCase(language)) {
            notes.add("Fallback templates currently support Java only.");
        }

        String generatedCode;
        if (description.contains("linked list")) {
            generatedCode = linkedListTemplate();
            notes.add("Linked list template includes insertion and display methods.");
        } else if (description.contains("binary search")) {
            generatedCode = binarySearchTemplate();
            notes.add("Binary search template uses iterative approach with O(log n) time.");
        } else {
            generatedCode = genericTemplate(request.problemDescription());
            notes.add("Generic solution template created from your problem statement.");
        }

        return new CodeGenerationResponse("java", generatedCode, notes);
    }

    private String buildSystemPrompt(String language) {
        return "You are DevMind, an expert software engineer. "
                + "Generate clean, runnable " + language + " code using OOP best practices. "
                + "Return only source code without markdown fences or explanations.";
    }

    private String buildUserPrompt(CodeGenerationRequest request) {
        String style = (request.style() == null || request.style().isBlank()) ? "clean and beginner-friendly" : request.style();
        return "Problem description:\n"
                + request.problemDescription()
                + "\n\nStyle preference: " + style
                + "\nRequirements: include meaningful method names and concise comments for non-obvious logic.";
    }

    private String sanitizeCodeBlock(String content) {
        String trimmed = content.trim();
        if (!trimmed.startsWith("```")) {
            return trimmed;
        }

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

    private String normalizeLanguage(String language) {
        if (language == null || language.isBlank()) {
            return "java";
        }
        return language.trim().toLowerCase(Locale.ROOT);
    }

    private String genericTemplate(String description) {
        String className = buildClassName(description);

        return "public class " + className + " {\n"
                + "\n"
                + "    // Entry method for solving the problem.\n"
                + "    public String solve(String input) {\n"
                + "        // TODO: Implement business logic based on requirements.\n"
                + "        return \"Processed: \" + input;\n"
                + "    }\n"
                + "\n"
                + "    public static void main(String[] args) {\n"
                + "        " + className + " app = new " + className + "();\n"
                + "        System.out.println(app.solve(\"sample\"));\n"
                + "    }\n"
                + "}\n";
    }

    private String binarySearchTemplate() {
        return "public class BinarySearchSolution {\n"
                + "\n"
                + "    public int search(int[] nums, int target) {\n"
                + "        int left = 0;\n"
                + "        int right = nums.length - 1;\n"
                + "\n"
                + "        while (left <= right) {\n"
                + "            int mid = left + (right - left) / 2;\n"
                + "\n"
                + "            if (nums[mid] == target) {\n"
                + "                return mid;\n"
                + "            }\n"
                + "\n"
                + "            if (nums[mid] < target) {\n"
                + "                left = mid + 1;\n"
                + "            } else {\n"
                + "                right = mid - 1;\n"
                + "            }\n"
                + "        }\n"
                + "\n"
                + "        return -1;\n"
                + "    }\n"
                + "}\n";
    }

    private String linkedListTemplate() {
        return "public class LinkedListSolution {\n"
                + "\n"
                + "    private static class Node {\n"
                + "        int value;\n"
                + "        Node next;\n"
                + "\n"
                + "        Node(int value) {\n"
                + "            this.value = value;\n"
                + "        }\n"
                + "    }\n"
                + "\n"
                + "    private Node head;\n"
                + "\n"
                + "    public void insertAtEnd(int value) {\n"
                + "        Node newNode = new Node(value);\n"
                + "        if (head == null) {\n"
                + "            head = newNode;\n"
                + "            return;\n"
                + "        }\n"
                + "\n"
                + "        Node current = head;\n"
                + "        while (current.next != null) {\n"
                + "            current = current.next;\n"
                + "        }\n"
                + "        current.next = newNode;\n"
                + "    }\n"
                + "\n"
                + "    public void printList() {\n"
                + "        Node current = head;\n"
                + "        while (current != null) {\n"
                + "            System.out.print(current.value + \" -> \");\n"
                + "            current = current.next;\n"
                + "        }\n"
                + "        System.out.println(\"null\");\n"
                + "    }\n"
                + "}\n";
    }

    private String buildClassName(String description) {
        String[] words = description.replaceAll("[^a-zA-Z0-9 ]", " ").trim().split("\\s+");
        StringBuilder classNameBuilder = new StringBuilder();

        for (String word : words) {
            if (word.isBlank()) {
                continue;
            }
            classNameBuilder.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                classNameBuilder.append(word.substring(1).toLowerCase(Locale.ROOT));
            }
            if (classNameBuilder.length() >= 28) {
                break;
            }
        }

        if (classNameBuilder.isEmpty()) {
            return "GeneratedSolution";
        }

        if (!Character.isJavaIdentifierStart(classNameBuilder.charAt(0))) {
            return "Solution" + classNameBuilder;
        }

        return classNameBuilder + "Solution";
    }
}
