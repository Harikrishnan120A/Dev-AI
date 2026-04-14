package com.devmind.testcase.service;

import com.devmind.ai.service.AiStructuredOutputService;
import com.devmind.testcase.dto.TestCaseGenerationRequest;
import com.devmind.testcase.dto.TestCaseGenerationResponse;
import com.devmind.testcase.dto.TestCaseItem;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class TemplateTestCaseGenerationService implements TestCaseGenerationService {

        private final AiStructuredOutputService aiStructuredOutputService;

        public TemplateTestCaseGenerationService(AiStructuredOutputService aiStructuredOutputService) {
                this.aiStructuredOutputService = aiStructuredOutputService;
        }

    @Override
    public TestCaseGenerationResponse generate(TestCaseGenerationRequest request) {
                Optional<TestCaseGenerationResponse> aiResponse = aiStructuredOutputService.generateJson(
                                buildSystemPrompt(),
                                buildUserPrompt(request),
                                TestCaseGenerationResponse.class
                );

                if (aiResponse.isPresent()) {
                        return sanitizeAiResponse(aiResponse.get());
                }

                return heuristicGenerate(request);
        }

        private TestCaseGenerationResponse heuristicGenerate(TestCaseGenerationRequest request) {
        String description = request.problemDescription().toLowerCase(Locale.ROOT);

        List<TestCaseItem> unitTests = new ArrayList<>();
        List<TestCaseItem> edgeCases = new ArrayList<>();
        List<TestCaseItem> sampleOutputs = new ArrayList<>();

        unitTests.add(new TestCaseItem(
                "Basic valid input",
                "Typical business input",
                "Expected successful response",
                "Checks the primary use-case flow"
        ));

        unitTests.add(new TestCaseItem(
                "Invalid input handling",
                "Null/blank required field",
                "Validation error",
                "Ensures request validation is active"
        ));

        edgeCases.add(new TestCaseItem(
                "Minimum boundary",
                "Smallest accepted value",
                "Correct boundary response",
                "Confirms lower bound handling"
        ));

        edgeCases.add(new TestCaseItem(
                "Maximum boundary",
                "Largest accepted value",
                "Correct boundary response",
                "Confirms upper bound handling"
        ));

        if (description.contains("sort")) {
            edgeCases.add(new TestCaseItem(
                    "Already sorted input",
                    "[1,2,3,4]",
                    "[1,2,3,4]",
                    "Detects unnecessary operations"
            ));

            edgeCases.add(new TestCaseItem(
                    "Reverse sorted input",
                    "[9,7,5,3,1]",
                    "[1,3,5,7,9]",
                    "Tests worst-case ordering"
            ));
        }

        sampleOutputs.add(new TestCaseItem(
                "Sample happy path",
                "Demo input",
                "Demo output",
                "Useful for API docs and demo"
        ));

        sampleOutputs.add(new TestCaseItem(
                "Sample failure path",
                "Invalid demo input",
                "Error message / validation payload",
                "Useful for frontend error-state handling"
        ));

        return new TestCaseGenerationResponse(unitTests, edgeCases, sampleOutputs);
    }

        private String buildSystemPrompt() {
                return "You are DevMind test-case generation engine. "
                                + "Create practical unit tests, edge cases, and sample output examples. "
                                + "Return strict JSON only in this shape: "
                                + "{\"unitTests\":[{\"name\":\"...\",\"input\":\"...\",\"expectedOutput\":\"...\",\"note\":\"...\"}],"
                                + "\"edgeCases\":[...],\"sampleOutputs\":[...]}. "
                                + "Do not include markdown fences.";
        }

        private String buildUserPrompt(TestCaseGenerationRequest request) {
                String signature = (request.methodSignature() == null || request.methodSignature().isBlank())
                                ? "Not provided"
                                : request.methodSignature();

                String outputFormat = (request.expectedOutputFormat() == null || request.expectedOutputFormat().isBlank())
                                ? "Human-readable"
                                : request.expectedOutputFormat();

                return "Problem description:\n"
                                + request.problemDescription()
                                + "\n\nMethod signature: " + signature
                                + "\nExpected output format: " + outputFormat;
        }

        private TestCaseGenerationResponse sanitizeAiResponse(TestCaseGenerationResponse response) {
                List<TestCaseItem> unit = response.unitTests() == null ? List.of() : response.unitTests();
                List<TestCaseItem> edge = response.edgeCases() == null ? List.of() : response.edgeCases();
                List<TestCaseItem> sample = response.sampleOutputs() == null ? List.of() : response.sampleOutputs();
                return new TestCaseGenerationResponse(unit, edge, sample);
        }
}
