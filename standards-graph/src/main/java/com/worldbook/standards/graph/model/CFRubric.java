package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CASE v1.1 CFRubric - Rubric definition
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFRubric {
    private String identifier;
    private String uri;
    private String title;
    private String description;
    private String lastChangeDateTime;

    @JsonProperty("CFRubricCriteria")
    private List<CFRubricCriterion> CFRubricCriteria;
}