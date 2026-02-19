package com.worldbook.standards.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
