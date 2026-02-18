package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CASE v1.1 CFDefinitions - Container for framework definitions
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFDefinitions {
    @JsonProperty("CFConcepts")
    private List<CFConcept> CFConcepts;

    @JsonProperty("CFSubjects")
    private List<CFSubject> CFSubjects;

    @JsonProperty("CFLicenses")
    private List<CFLicense> CFLicenses;

    @JsonProperty("CFItemTypes")
    private List<CFItemType> CFItemTypes;

    @JsonProperty("CFAssociationGroupings")
    private List<CFAssociationGrouping> CFAssociationGroupings;
}