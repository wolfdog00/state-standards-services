package com.worldbook.standards.service;

import com.worldbook.standards.repository.NeptuneRepository;
import com.worldbook.standards.repository.StandardsS3Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StandardsImportServiceTest {

    @Mock
    private NeptuneRepository neptuneRepository;

    @Mock
    private StandardsS3Repository s3Repository;

    private StandardsImportService standardsImportService;

    @BeforeEach
    void setUp() {
        standardsImportService = new StandardsImportService(neptuneRepository, s3Repository);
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
