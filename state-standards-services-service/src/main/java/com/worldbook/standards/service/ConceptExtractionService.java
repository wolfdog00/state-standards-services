package com.worldbook.standards.service;

import com.worldbook.standards.model.ConceptResult;
import com.worldbook.standards.model.ConceptsOutput;
import com.worldbook.standards.model.StandardNode;
import com.worldbook.standards.repository.NeptuneRepository;
import com.worldbook.standards.repository.StandardsS3Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class ConceptExtractionService {

    private final NeptuneRepository neptuneRepository;
    private final BedrockService bedrockService;
    private final StandardsS3Repository s3Repository;
    private final String defaultPromptVersion;
    private final long batchDelayMs;

    /**
     * Extract concepts asynchronously for all leaf standards in a state
     */
    @Async
    public void extractConceptsAsync(String state, String jobId, String promptVersion) {
        MDC.put("jobId", jobId);
        try {
            log.info("Concept extraction started for state: {}", state);

            // Resolve prompt version
            String version = (promptVersion != null && !promptVersion.isEmpty())
                ? promptVersion
                : defaultPromptVersion;

            // Load prompt template from S3
            String promptTemplate = s3Repository.readPromptTemplate(version);
            log.info("Loaded prompt template version: {}", version);

            // Query Neptune for leaf nodes
            List<StandardNode> leafNodes = neptuneRepository.getLeafNodes(state);
            log.info("Found {} leaf nodes for state: {}", leafNodes.size(), state);

            List<ConceptResult> results = new ArrayList<>();
            int successCount = 0;
            int failureCount = 0;

            for (int i = 0; i < leafNodes.size(); i++) {
                StandardNode leaf = leafNodes.get(i);

                try {
                    // Get path from leaf to root
                    List<StandardNode> path = neptuneRepository.getPathToRoot(leaf.getId());

                    // Build prompt with placeholder substitution
                    String prompt = buildPrompt(promptTemplate, leaf, path);

                    // Call Bedrock
                    String concept = bedrockService.invoke(prompt);

                    results.add(ConceptResult.builder()
                        .standardId(leaf.getId())
                        .code(leaf.getCode())
                        .concept(concept != null ? concept.trim() : null)
                        .description(leaf.getDescription())
                        .build());
                    successCount++;
                } catch (Exception e) {
                    log.warn("Failed to extract concept for standard {}: {}", leaf.getId(), e.getMessage());
                    results.add(ConceptResult.builder()
                        .standardId(leaf.getId())
                        .code(leaf.getCode())
                        .description(leaf.getDescription())
                        .error(e.getMessage())
                        .build());
                    failureCount++;
                }

                if ((i + 1) % 100 == 0) {
                    log.info("Processed {}/{} standards", i + 1, leafNodes.size());
                }

                // Throttle between Bedrock calls
                if (batchDelayMs > 0 && i < leafNodes.size() - 1) {
                    Thread.sleep(batchDelayMs);
                }
            }

            // Build output
            ConceptsOutput output = ConceptsOutput.builder()
                .sourceFile(String.format("case/%s/incoming", state))
                .generatedAt(Instant.now().toString())
                .model(bedrockService.getModelId())
                .promptVersion(version)
                .totalProcessed(results.size())
                .successCount(successCount)
                .failureCount(failureCount)
                .concepts(results)
                .build();

            // Write to S3
            s3Repository.writeConceptsOutput(state, output);

            log.info("Concept extraction completed for state: {}. Total: {}, Success: {}, Failed: {}",
                state, results.size(), successCount, failureCount);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Concept extraction interrupted for state: {}", state, e);
            throw new RuntimeException("Concept extraction interrupted for state: " + state, e);
        } catch (Exception e) {
            log.error("Concept extraction failed for state: {}", state, e);
            throw new RuntimeException("Concept extraction failed for state: " + state, e);
        } finally {
            MDC.remove("jobId");
        }
    }

    /**
     * Generate a unique job ID for concept extraction
     */
    public String generateJobId(String state) {
        return String.format("concepts-%s-%d", state, Instant.now().toEpochMilli());
    }

    private String buildPrompt(String template, StandardNode leaf, List<StandardNode> path) {
        String pathStr = path.stream()
            .map(node -> String.format("%s: %s", node.getCode(), node.getDescription()))
            .collect(Collectors.joining("\n  "));

        String grades = leaf.getGrades() != null
            ? String.join(", ", leaf.getGrades())
            : "";

        return template
            .replace("{{CODE}}", leaf.getCode() != null ? leaf.getCode() : "")
            .replace("{{DESCRIPTION}}", leaf.getDescription() != null ? leaf.getDescription() : "")
            .replace("{{GRADES}}", grades)
            .replace("{{PATH}}", pathStr);
    }
}
