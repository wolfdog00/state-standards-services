package com.worldbook.standards.graph.repository;

import com.worldbook.standards.graph.model.CFItem;
import com.worldbook.standards.graph.model.StandardNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.GraphTraversalSource;
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.__;
import org.apache.tinkerpop.gremlin.structure.Vertex;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class NeptuneRepository {

    private final GraphTraversalSource g;

    /**
     * Delete all vertices for a given state to ensure idempotent imports
     */
    public void deleteVerticesByState(String state) {
        log.info("Deleting all vertices for state: {}", state);
        try {
            // Delete all vertices with the state property (regardless of label)
            g.V()
                .has("state", state)
                .drop()
                .iterate();
            log.info("Successfully deleted vertices for state: {}", state);
        } catch (Exception e) {
            log.error("Error deleting vertices for state: {}", state, e);
            throw new RuntimeException("Failed to delete vertices for state: " + state, e);
        }
    }

    /**
     * Add a standard vertex to Neptune
     */
    public void addVertex(CFItem item, String state) {
        try {
            // Use CFItemType as label (Standard, Benchmark, Strand, etc.)
            // Fallback to "CFItem" if type is null/empty
            String label = (item.getCFItemType() != null && !item.getCFItemType().isEmpty())
                ? item.getCFItemType()
                : "CFItem";

            g.addV(label)
                .property("id", item.getIdentifier())
                .property("uri", item.getUri())
                .property("code", item.getHumanCodingScheme() != null ? item.getHumanCodingScheme() : "")
                .property("description", item.getFullStatement() != null ? item.getFullStatement() : "")
                .property("type", item.getCFItemType() != null ? item.getCFItemType() : "")
                .property("grades", item.getEducationLevel() != null ? String.join(",", item.getEducationLevel()) : "")
                .property("state", state)
                .property("lastChangeDateTime", item.getLastChangeDateTime() != null ? item.getLastChangeDateTime() : "")
                .iterate();

            log.debug("Added vertex with label '{}': {}", label, item.getIdentifier());
        } catch (Exception e) {
            log.error("Error adding vertex for item: {}", item.getIdentifier(), e);
            throw new RuntimeException("Failed to add vertex: " + item.getIdentifier(), e);
        }
    }

    /**
     * Add an edge between child and parent vertices
     * @param childId the child vertex identifier
     * @param parentId the parent vertex identifier
     * @param associationId the association identifier
     * @param associationType the association type
     * @param sequence the sequence number
     */
    public void addEdge(String childId, String parentId, String associationId, String associationType, Integer sequence) {
        try {
            g.V()
                .has("id", childId)
                .as("child")
                .V()
                .has("id", parentId)
                .as("parent")
                .addE("isChildOf")
                .from("child")
                .to("parent")
                .property("id", associationId)
                .property("type", associationType != null ? associationType : "")
                .property("sequence", sequence != null ? sequence : 0)
                .iterate();

            log.debug("Added edge from {} to {}", childId, parentId);
        } catch (Exception e) {
            log.error("Error adding edge from {} to {}", childId, parentId, e);
            throw new RuntimeException("Failed to add edge from " + childId + " to " + parentId, e);
        }
    }

    /**
     * Check if a vertex exists by its ID
     */
    public boolean vertexExists(String vertexId) {
        try {
            // Check by property "id" (works across all labels)
            return g.V()
                .has("id", vertexId)
                .hasNext();
        } catch (Exception e) {
            log.error("Error checking if vertex exists: {}", vertexId, e);
            return false;
        }
    }

    /**
     * Get all leaf nodes (standards with no children) for a state
     */
    public List<StandardNode> getLeafNodes(String state) {
        log.info("Getting leaf nodes for state: {}", state);
        List<StandardNode> leaves = new ArrayList<>();

        try {
            // Find vertices with no incoming "isChildOf" edges (works across all labels)
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> results = (List<Map<String, Object>>) (Object) g.V()
                .has("state", state)
                .not(__.in("isChildOf"))
                .valueMap("id", "code", "description", "type", "grades")
                .toList();

            for (Map<String, Object> result : results) {
                StandardNode node = StandardNode.builder()
                    .id(getFirstValue(result, "id"))
                    .code(getFirstValue(result, "code"))
                    .description(getFirstValue(result, "description"))
                    .type(getFirstValue(result, "type"))
                    .grades(parseGrades(getFirstValue(result, "grades")))
                    .build();
                leaves.add(node);
            }

            log.info("Found {} leaf nodes for state: {}", leaves.size(), state);
            return leaves;
        } catch (Exception e) {
            log.error("Error getting leaf nodes for state: {}", state, e);
            throw new RuntimeException("Failed to get leaf nodes for state: " + state, e);
        }
    }

    /**
     * Get the path from a leaf node to the root
     */
    public List<StandardNode> getPathToRoot(String leafId) {
        log.info("Getting path to root for leaf: {}", leafId);
        List<StandardNode> path = new ArrayList<>();

        try {
            // Start from the leaf and traverse up to the root
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> results = (List<Map<String, Object>>) (Object) g.V()
                .has("id", leafId)
                .repeat(__.out("isChildOf"))
                .emit()
                .valueMap("id", "code", "description", "type", "grades")
                .toList();

            // Add the leaf node itself first
            @SuppressWarnings("unchecked")
            Map<String, Object> leafNode = (Map<String, Object>) (Object) g.V()
                .has("id", leafId)
                .valueMap("id", "code", "description", "type", "grades")
                .next();

            path.add(StandardNode.builder()
                .id(getFirstValue(leafNode, "id"))
                .code(getFirstValue(leafNode, "code"))
                .description(getFirstValue(leafNode, "description"))
                .type(getFirstValue(leafNode, "type"))
                .grades(parseGrades(getFirstValue(leafNode, "grades")))
                .build());

            // Add parent nodes
            for (Map<String, Object> result : results) {
                StandardNode node = StandardNode.builder()
                    .id(getFirstValue(result, "id"))
                    .code(getFirstValue(result, "code"))
                    .description(getFirstValue(result, "description"))
                    .type(getFirstValue(result, "type"))
                    .grades(parseGrades(getFirstValue(result, "grades")))
                    .build();
                path.add(node);
            }

            log.info("Found path with {} nodes for leaf: {}", path.size(), leafId);
            return path;
        } catch (Exception e) {
            log.error("Error getting path to root for leaf: {}", leafId, e);
            throw new RuntimeException("Failed to get path to root for leaf: " + leafId, e);
        }
    }

    /**
     * Get the state of a standard by its ID
     */
    public String getStateByStandardId(String standardId) {
        try {
            return g.V()
                .has("id", standardId)
                .values("state")
                .next()
                .toString();
        } catch (Exception e) {
            log.error("Error getting state for standard: {}", standardId, e);
            return null;
        }
    }

    private String getFirstValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            return list.isEmpty() ? "" : list.get(0).toString();
        }
        return value != null ? value.toString() : "";
    }

    private List<String> parseGrades(String gradesStr) {
        if (gradesStr == null || gradesStr.isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(gradesStr.split(","));
    }
}