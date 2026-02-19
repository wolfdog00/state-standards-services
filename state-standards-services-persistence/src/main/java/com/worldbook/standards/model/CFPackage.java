package com.worldbook.standards.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFPackage {
    @JsonProperty("CFDocument")
    private CFDocument CFDocument;

    @JsonProperty("CFItems")
    private List<CFItem> CFItems;

    @JsonProperty("CFAssociations")
    private List<CFAssociation> CFAssociations;

    @JsonProperty("CFDefinitions")
    private CFDefinitions CFDefinitions;

    @JsonProperty("CFRubrics")
    private List<CFRubric> CFRubrics;
}
