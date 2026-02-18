package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CASE v1.1 CFRubricCriterionLevel - Rubric criterion level
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFRubricCriterionLevel {
    private String identifier;
    private String uri;
    private String description;
    private String quality;
    private String score;
    private String feedback;
    private Integer position;
}