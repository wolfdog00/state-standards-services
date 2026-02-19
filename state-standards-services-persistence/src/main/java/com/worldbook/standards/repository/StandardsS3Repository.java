package com.worldbook.standards.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldbook.standards.model.CFPackage;
import com.worldbook.standards.model.ConceptsOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@RequiredArgsConstructor
public class StandardsS3Repository {

    private final S3Client s3Client;
    private final ObjectMapper objectMapper;
    private final String bucket;
    private final String basePath;

    /**
     * Read a CASE package JSON from S3
     * Used by StandardsImportService
     */
    public CFPackage readCasePackage(String state, String filename) {
        String key = String.format("%s/%s/incoming/%s", basePath, state, filename);
        log.info("Reading CASE package from S3: {}", key);
        try {
            return readFromS3(key, CFPackage.class);
        } catch (IOException e) {
            log.error("Error reading CASE package from S3: {}", key, e);
            throw new RuntimeException("Failed to read CASE package from S3: " + key, e);
        }
    }

    /**
     * Write concept extraction results to S3
     * Used by ConceptExtractionService
     */
    public void writeConceptsOutput(String state, ConceptsOutput output) {
        String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String key = String.format("%s/%s/concepts/concepts-%s.json", basePath, state, date);
        log.info("Writing concepts output to S3: {}", key);

        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(output);
            PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType("application/json")
                .build();
            s3Client.putObject(putRequest, RequestBody.fromString(json));
            log.info("Successfully wrote concepts output to S3: {}", key);
        } catch (Exception e) {
            log.error("Error writing concepts output to S3: {}", key, e);
            throw new RuntimeException("Failed to write concepts output to S3: " + key, e);
        }
    }

    /**
     * Read a prompt template. Tries S3 first, falls back to classpath resource.
     * Used by ConceptExtractionService
     */
    public String readPromptTemplate(String version) {
        String key = String.format("standards/prompts/concept-extraction-%s.txt", version);

        // Try S3 first
        try {
            log.info("Reading prompt template from S3: {}", key);
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

            try (ResponseInputStream<GetObjectResponse> response = s3Client.getObject(getObjectRequest)) {
                return new String(response.readAllBytes());
            }
        } catch (Exception e) {
            log.info("Prompt template not found in S3 ({}), falling back to classpath", e.getMessage());
        }

        // Fall back to classpath
        String classpathResource = String.format("prompts/concept-extraction-%s.txt", version);
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(classpathResource)) {
            if (is != null) {
                log.info("Loaded prompt template from classpath: {}", classpathResource);
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            log.error("Error reading prompt template from classpath: {}", classpathResource, e);
        }

        throw new RuntimeException("Prompt template not found in S3 or classpath for version: " + version);
    }

    private <T> T readFromS3(String key, Class<T> clazz) throws IOException {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .build();

        try (ResponseInputStream<GetObjectResponse> response = s3Client.getObject(getObjectRequest)) {
            return objectMapper.readValue(response, clazz);
        }
    }
}
