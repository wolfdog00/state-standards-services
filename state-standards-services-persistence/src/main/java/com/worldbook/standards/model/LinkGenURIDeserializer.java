package com.worldbook.standards.model;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;

public class LinkGenURIDeserializer extends JsonDeserializer<LinkGenURI> {

    @Override
    public LinkGenURI deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        if (node.isTextual()) {
            return LinkGenURI.builder()
                .uri(node.asText())
                .build();
        }

        return LinkGenURI.builder()
            .title(node.has("title") ? node.get("title").asText() : null)
            .identifier(node.has("identifier") ? node.get("identifier").asText() : null)
            .uri(node.has("uri") ? node.get("uri").asText() : null)
            .build();
    }
}
