package com.worldbook.standards.graph.service;

import com.worldbook.standards.graph.model.LeavesResponse;
import com.worldbook.standards.graph.model.PathResponse;
import com.worldbook.standards.graph.model.StandardNode;
import com.worldbook.standards.graph.repository.NeptuneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class StandardsQueryService {

    private final NeptuneRepository neptuneRepository;

    /**
     * Get all leaf nodes for a state
     */
    public LeavesResponse getLeaves(String state) {
        log.info("Getting leaves for state: {}", state);

        List<StandardNode> leaves = neptuneRepository.getLeafNodes(state);

        return LeavesResponse.builder()
            .state(state)
            .count(leaves.size())
            .leaves(leaves)
            .build();
    }

    /**
     * Get the path from a leaf node to the root
     */
    public PathResponse getPath(String state, String leafId) {
        log.info("Getting path for leaf: {} in state: {}", leafId, state);

        List<StandardNode> path = neptuneRepository.getPathToRoot(leafId);

        // Create flat path string
        String flatPath = path.stream()
            .map(StandardNode::getCode)
            .filter(code -> code != null && !code.isEmpty())
            .collect(Collectors.joining(" > "));

        return PathResponse.builder()
            .state(state)
            .leafId(leafId)
            .path(path)
            .flatPath(flatPath)
            .build();
    }
}