package com.worldbook.standards.graph.resource;

import com.worldbook.standards.graph.api.StandardsApi;
import com.worldbook.standards.graph.model.ImportRequest;
import com.worldbook.standards.graph.model.ImportResponse;
import com.worldbook.standards.graph.model.LeavesResponse;
import com.worldbook.standards.graph.model.PathResponse;
import com.worldbook.standards.graph.service.StandardsImportService;
import com.worldbook.standards.graph.service.StandardsQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class StandardsResource implements StandardsApi {

    private final StandardsImportService standardsImportService;
    private final StandardsQueryService standardsQueryService;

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
}