package com.worldbook.standards.graph.service;

import com.worldbook.standards.graph.model.LeavesResponse;
import com.worldbook.standards.graph.model.PathResponse;
import com.worldbook.standards.graph.model.StandardNode;
import com.worldbook.standards.graph.repository.NeptuneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StandardsQueryServiceTest {

    @Mock
    private NeptuneRepository neptuneRepository;

    private StandardsQueryService standardsQueryService;

    @BeforeEach
    void setUp() {
        standardsQueryService = new StandardsQueryService(neptuneRepository);
    }

    @Test
    void testGetLeaves() {
        // Given
        String state = "georgia";
        List<StandardNode> mockLeaves = Arrays.asList(
            StandardNode.builder()
                .id("leaf1")
                .code("ELAGSE1.1")
                .description("Standard 1")
                .type("Standard")
                .grades(Arrays.asList("1"))
                .build(),
            StandardNode.builder()
                .id("leaf2")
                .code("ELAGSE1.2")
                .description("Standard 2")
                .type("Standard")
                .grades(Arrays.asList("1"))
                .build()
        );

        when(neptuneRepository.getLeafNodes(state)).thenReturn(mockLeaves);

        // When
        LeavesResponse response = standardsQueryService.getLeaves(state);

        // Then
        assertNotNull(response);
        assertEquals(state, response.getState());
        assertEquals(2, response.getCount());
        assertEquals(2, response.getLeaves().size());
        verify(neptuneRepository, times(1)).getLeafNodes(state);
    }

    @Test
    void testGetPath() {
        // Given
        String state = "georgia";
        String leafId = "leaf1";
        List<StandardNode> mockPath = Arrays.asList(
            StandardNode.builder()
                .id("leaf1")
                .code("ELAGSE1.1")
                .description("Standard 1")
                .type("Standard")
                .grades(Arrays.asList("1"))
                .build(),
            StandardNode.builder()
                .id("parent1")
                .code("ELAGSE1")
                .description("Grade 1 ELA")
                .type("Strand")
                .grades(Arrays.asList("1"))
                .build(),
            StandardNode.builder()
                .id("root1")
                .code("ELAGSE")
                .description("English Language Arts")
                .type("Subject")
                .grades(Arrays.asList("K-12"))
                .build()
        );

        when(neptuneRepository.getPathToRoot(leafId)).thenReturn(mockPath);

        // When
        PathResponse response = standardsQueryService.getPath(state, leafId);

        // Then
        assertNotNull(response);
        assertEquals(state, response.getState());
        assertEquals(leafId, response.getLeafId());
        assertEquals(3, response.getPath().size());
        assertEquals("ELAGSE1.1 > ELAGSE1 > ELAGSE", response.getFlatPath());
        verify(neptuneRepository, times(1)).getPathToRoot(leafId);
    }
}