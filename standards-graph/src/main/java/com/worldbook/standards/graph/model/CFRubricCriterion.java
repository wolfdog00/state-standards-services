package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CASE v1.1 CFRubricCriterion - Rubric criterion
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFRubricCriterion {
    private String identifier;
    private String uri;
    private String category;
    private String description;
    private String weight;
    private Integer position;

    @JsonProperty("CFRubricCriterionLevels")
    private List<CFRubricCriterionLevel> CFRubricCriterionLevels;

    @JsonProperty("CFItemURI")
    private LinkURI CFItemURI;
}