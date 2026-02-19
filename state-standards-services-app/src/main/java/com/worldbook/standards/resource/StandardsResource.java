package com.worldbook.standards.resource;

import com.worldbook.standards.api.StandardsApi;
import com.worldbook.standards.dto.*;
import com.worldbook.standards.service.ConceptExtractionService;
import com.worldbook.standards.service.StandardsImportService;
import com.worldbook.standards.service.StandardsQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class StandardsResource implements StandardsApi {

    private final StandardsImportService standardsImportService;
    private final StandardsQueryService standardsQueryService;
    private final ConceptExtractionService conceptExtractionService;

    @Override
    public ImportResponse importStandards(ImportRequest request) {
        log.info("Received import request for state: {}", request.getState());

        String jobId = standardsImportService.generateJobId(request.getState());

        // Start async import
        standardsImportService.importStandardsAsync(request.getState(), jobId, request.getFilename());

        // Return 202 immediately
        return ImportResponse.builder()
            .jobId(jobId)
            .status("processing")
            .message("Import started for state: " + request.getState())
            .state(request.getState())
            .build();
    }

    @Override
    public LeavesResponse getLeaves(String state) {
        log.info("Getting leaves for state: {}", state);
        return standardsQueryService.getLeaves(state);
    }

    @Override
    public PathResponse getPath(String state, String leafId) {
        log.info("Getting path for leaf: {} in state: {}", leafId, state);
        return standardsQueryService.getPath(state, leafId);
    }

    @Override
    public ConceptExtractionResponse extractConcepts(String state, ConceptExtractionRequest request) {
        log.info("Received concept extraction request for state: {}", state);

        String jobId = conceptExtractionService.generateJobId(state);

        // Start async extraction
        String promptVersion = request != null ? request.getPromptVersion() : null;
        conceptExtractionService.extractConceptsAsync(state, jobId, promptVersion);

        // Return 202 immediately
        return ConceptExtractionResponse.builder()
            .jobId(jobId)
            .status("processing")
            .message("Concept extraction started for state: " + state)
            .state(state)
            .build();
    }
}
