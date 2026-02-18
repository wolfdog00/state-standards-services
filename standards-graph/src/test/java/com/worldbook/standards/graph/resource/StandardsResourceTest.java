package com.worldbook.standards.graph.resource;

import com.worldbook.standards.graph.model.*;
import com.worldbook.standards.graph.service.StandardsImportService;
import com.worldbook.standards.graph.service.StandardsQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StandardsResourceTest {

    @Mock
    private StandardsImportService standardsImportService;

    @Mock
    private StandardsQueryService standardsQueryService;

    private StandardsResource standardsResource;

    @BeforeEach
    void setUp() {
        standardsResource = new StandardsResource(standardsImportService, standardsQueryService);
    }

    @Test
    void testImportStandards() {
        // Given
        ImportRequest request = ImportRequest.builder()
            .state("georgia")
                .filename("_STANDARDS_JSON.json")
            .build();

        String expectedJobId = "import-georgia-1234567890";
        when(standardsImportService.generateJobId("georgia")).thenReturn(expectedJobId);

        // When
        ImportResponse response = standardsResource.importStandards(request);

        // Then
        assertNotNull(response);
        assertEquals(expectedJobId, response.getJobId());
        assertEquals("processing", response.getStatus());
        assertEquals("georgia", response.getState());
        assertTrue(response.getMessage().contains("georgia"));

        verify(standardsImportService, times(1)).generateJobId("georgia");
        verify(standardsImportService, times(1)).importStandardsAsync("georgia", expectedJobId, "_STANDARDS_JSON.json");
    }

    @Test
    void testGetLeaves() {
        // Given
        String state = "georgia";
        LeavesResponse expectedResponse = LeavesResponse.builder()
            .state(state)
            .count(2)
            .leaves(Arrays.asList(
                StandardNode.builder().id("leaf1").code("ELAGSE1.1").build(),
                StandardNode.builder().id("leaf2").code("ELAGSE1.2").build()
            ))
            .build();

        when(standardsQueryService.getLeaves(state)).thenReturn(expectedResponse);

        // When
        LeavesResponse response = standardsResource.getLeaves(state);

        // Then
        assertNotNull(response);
        assertEquals(state, response.getState());
        assertEquals(2, response.getCount());
        verify(standardsQueryService, times(1)).getLeaves(state);
    }

    @Test
    void testGetPath() {
        // Given
        String state = "georgia";
        String leafId = "leaf1";
        PathResponse expectedResponse = PathResponse.builder()
            .state(state)
            .leafId(leafId)
            .path(Arrays.asList(
                StandardNode.builder().id("leaf1").code("ELAGSE1.1").build(),
                StandardNode.builder().id("parent1").code("ELAGSE1").build()
            ))
            .flatPath("ELAGSE1.1 > ELAGSE1")
            .build();

        when(standardsQueryService.getPath(state, leafId)).thenReturn(expectedResponse);

        // When
        PathResponse response = standardsResource.getPath(state, leafId);

        // Then
        assertNotNull(response);
        assertEquals(state, response.getState());
        assertEquals(leafId, response.getLeafId());
        assertEquals(2, response.getPath().size());
        verify(standardsQueryService, times(1)).getPath(state, leafId);
    }
}