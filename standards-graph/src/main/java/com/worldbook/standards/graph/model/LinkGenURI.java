package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CASE v1.1 LinkGenURI - Generic reference (can be to any resource)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonDeserialize(using = LinkGenURIDeserializer.class)
public class LinkGenURI {
    private String title;
    private String identifier;
    private String uri;
}