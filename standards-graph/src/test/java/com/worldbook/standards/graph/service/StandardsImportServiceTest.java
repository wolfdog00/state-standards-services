package com.worldbook.standards.graph.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldbook.standards.graph.repository.NeptuneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.s3.S3Client;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StandardsImportServiceTest {

    @Mock
    private S3Client s3Client;

    @Mock
    private NeptuneRepository neptuneRepository;

    private ObjectMapper objectMapper;
    private StandardsImportService standardsImportService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        standardsImportService = new StandardsImportService(
            s3Client,
            neptuneRepository,
            objectMapper,
            "test-bucket",
            "test-path"
        );
    }

    @Test
    void testGenerateJobId() throws InterruptedException {
        // When
        String jobId1 = standardsImportService.generateJobId("georgia");
        Thread.sleep(10); // Ensure different timestamps
        String jobId2 = standardsImportService.generateJobId("georgia");

        // Then
        assertNotNull(jobId1);
        assertNotNull(jobId2);
        assertTrue(jobId1.startsWith("import-georgia-"));
        assertTrue(jobId2.startsWith("import-georgia-"));
        assertNotEquals(jobId1, jobId2); // Should be unique due to timestamp
    }
}