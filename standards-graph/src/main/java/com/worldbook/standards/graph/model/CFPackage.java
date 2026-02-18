package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CASE v1.1 CFPackage - Top-level container for CASE framework data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFPackage {
    @JsonProperty("CFDocument")
    private CFDocument CFDocument;

    @JsonProperty("CFItems")
    private java.util.List<CFItem> CFItems;

    @JsonProperty("CFAssociations")
    private java.util.List<CFAssociation> CFAssociations;

    @JsonProperty("CFDefinitions")
    private CFDefinitions CFDefinitions;

    @JsonProperty("CFRubrics")
    private java.util.List<CFRubric> CFRubrics;
}