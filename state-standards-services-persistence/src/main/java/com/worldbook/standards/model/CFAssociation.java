package com.worldbook.standards.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFAssociation {
    private String identifier;
    private String uri;
    private String associationType;
    private Integer sequenceNumber;

    @JsonProperty("CFDocumentURI")
    private LinkURI CFDocumentURI;

    private LinkGenURI originNodeURI;
    private LinkGenURI destinationNodeURI;

    @JsonProperty("CFAssociationGroupingURI")
    private LinkURI CFAssociationGroupingURI;

    private String lastChangeDateTime;
}
