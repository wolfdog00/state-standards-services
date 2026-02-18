package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CASE v1.1 CFItem - Competency statement
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFItem {
    private String identifier;
    private String uri;
    private String fullStatement;
    private String alternativeLabel;

    @JsonProperty("CFItemType")
    private String CFItemType;

    @JsonProperty("CFItemTypeURI")
    private LinkURI CFItemTypeURI;

    private String humanCodingScheme;
    private String listEnumeration;
    private String abbreviatedStatement;
    private String conceptKeywords;
    private List<LinkURI> conceptKeywordsURI;
    private String notes;
    private String language;
    private List<String> educationLevel;

    @JsonProperty("CFDocumentURI")
    private LinkURI CFDocumentURI;

    private String lastChangeDateTime;
    private String statusStartDate;
    private String statusEndDate;
    private LinkURI licenseURI;
}