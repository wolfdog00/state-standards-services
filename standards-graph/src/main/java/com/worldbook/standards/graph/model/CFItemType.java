package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CASE v1.1 CFItemType - Item type definition
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFItemType {
    private String identifier;
    private String uri;
    private String title;
    private String description;
    private String hierarchyCode;
    private String typeCode;
    private String lastChangeDateTime;
}