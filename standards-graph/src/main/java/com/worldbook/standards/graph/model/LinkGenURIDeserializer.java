package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;

/**
 * Custom deserializer for LinkGenURI that handles both string and object values
 */
public class LinkGenURIDeserializer extends JsonDeserializer<LinkGenURI> {

    @Override
    public LinkGenURI deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        // If it's a string, create a simple LinkGenURI with just the uri
        if (node.isTextual()) {
            return LinkGenURI.builder()
                .uri(node.asText())
                .build();
        }

        // If it's an object, deserialize normally
        return LinkGenURI.builder()
            .title(node.has("title") ? node.get("title").asText() : null)
            .identifier(node.has("identifier") ? node.get("identifier").asText() : null)
            .uri(node.has("uri") ? node.get("uri").asText() : null)
            .build();
    }
}