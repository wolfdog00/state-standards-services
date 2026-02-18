package com.worldbook.standards.graph.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldbook.standards.graph.model.CFAssociation;
import com.worldbook.standards.graph.model.CFItem;
import com.worldbook.standards.graph.model.CFPackage;
import com.worldbook.standards.graph.repository.NeptuneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.IOException;
import java.time.Instant;

@Slf4j
@RequiredArgsConstructor
public class StandardsImportService {

    private final S3Client s3Client;
    private final NeptuneRepository neptuneRepository;
    private final ObjectMapper objectMapper;
    private final String s3Bucket;
    private final String s3BasePath;

    /**
     * Import standards asynchronously
     */
    @Async
    public void importStandardsAsync(String state, String jobId, String filename) {
        MDC.put("jobId", jobId);
        try {
            log.info("Import started for state: {}", state);

            // Default filename if not provided
            if (filename == null || filename.isEmpty()) {
                filename = state.toUpperCase() + "_STANDARDS_JSON.json";
            }

            // Delete existing vertices for state to ensure idempotent import
            log.info("Deleting existing vertices for state: {}", state);
            neptuneRepository.deleteVerticesByState(state);

            // Read single JSON file from S3 containing CASE package
            String filePath = String.format("%s/%s/incoming/%s", s3BasePath, state, filename);
            log.info("Reading standards from S3: {}", filePath);
            CFPackage cfPackage = readFromS3(filePath, CFPackage.class);

            if (cfPackage == null) {
                log.error("No CFPackage found in S3 at: {}", filePath);
                throw new RuntimeException("No CFPackage found for state: " + state);
            }

            // Import vertices
            if (cfPackage.getCFItems() != null && !cfPackage.getCFItems().isEmpty()) {
                log.info("Importing {} CFItems as vertices", cfPackage.getCFItems().size());
                int itemCount = 0;
                for (CFItem item : cfPackage.getCFItems()) {
                    neptuneRepository.addVertex(item, state);
                    itemCount++;
                    if (itemCount % 100 == 0) {
                        log.info("Imported {}/{} items", itemCount, cfPackage.getCFItems().size());
                    }
                }
                log.info("Successfully imported {} vertices", itemCount);
            } else {
                log.warn("No CFItems found in CFPackage");
            }

            // Import edges
            if (cfPackage.getCFAssociations() != null && !cfPackage.getCFAssociations().isEmpty()) {
                log.info("Importing {} CFAssociations as edges", cfPackage.getCFAssociations().size());
                int edgeCount = 0;
                int orphanedCount = 0;

                for (CFAssociation assoc : cfPackage.getCFAssociations()) {
                    // Skip if not "isChildOf" type
                    if (assoc.getAssociationType() == null || !assoc.getAssociationType().equalsIgnoreCase("isChildOf")) {
                        continue;
                    }

                    // Get child and parent IDs
                    String childId = assoc.getOriginNodeURI() != null ? assoc.getOriginNodeURI().getIdentifier() : null;
                    String parentId = assoc.getDestinationNodeURI() != null ? assoc.getDestinationNodeURI().getIdentifier() : null;

                    if (childId == null || parentId == null) {
                        log.warn("Skipping association {} with null origin or destination", assoc.getIdentifier());
                        orphanedCount++;
                        continue;
                    }

                    // Check if both vertices exist
                    if (!neptuneRepository.vertexExists(childId)) {
                        log.warn("Child vertex {} does not exist for association {}", childId, assoc.getIdentifier());
                        orphanedCount++;
                        continue;
                    }

                    if (!neptuneRepository.vertexExists(parentId)) {
                        log.warn("Parent vertex {} does not exist for association {}", parentId, assoc.getIdentifier());
                        orphanedCount++;
                        continue;
                    }

                    // Add edge
                    neptuneRepository.addEdge(
                        childId,
                        parentId,
                        assoc.getIdentifier(),
                        assoc.getAssociationType(),
                        assoc.getSequenceNumber()
                    );
                    edgeCount++;

                    if (edgeCount % 100 == 0) {
                        log.info("Imported {}/{} edges", edgeCount, cfPackage.getCFAssociations().size());
                    }
                }

                log.info("Successfully imported {} edges", edgeCount);
                if (orphanedCount > 0) {
                    log.warn("Skipped {} orphaned associations", orphanedCount);
                }
            } else {
                log.warn("No CFAssociations found in CFPackage");
            }

            log.info("Import completed successfully for state: {}", state);
        } catch (Exception e) {
            log.error("Import failed for state: {}", state, e);
            throw new RuntimeException("Import failed for state: " + state, e);
        } finally {
            MDC.remove("jobId");
        }
    }

    /**
     * Generate a unique job ID
     */
    public String generateJobId(String state) {
        return String.format("import-%s-%d", state, Instant.now().toEpochMilli());
    }

    /**
     * Read a JSON file from S3 and deserialize it
     */
    private <T> T readFromS3(String key, Class<T> clazz) throws IOException {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
            .bucket(s3Bucket)
            .key(key)
            .build();

        try (ResponseInputStream<GetObjectResponse> response = s3Client.getObject(getObjectRequest)) {
            return objectMapper.readValue(response, clazz);
        }
    }
}