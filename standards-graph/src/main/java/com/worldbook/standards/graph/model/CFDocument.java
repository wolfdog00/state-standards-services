package com.worldbook.standards.graph.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CASE v1.1 CFDocument - Framework metadata
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CFDocument {
    private String identifier;
    private String uri;
    private String creator;
    private String title;
    private String lastChangeDateTime;
    private String officialSourceURL;
    private String publisher;
    private String description;
    private List<String> subject;
    private List<LinkURI> subjectURI;
    private String language;
    private String version;
    private String adoptionStatus;
    private String statusStartDate;
    private String statusEndDate;
    private LinkURI licenseURI;
    private String notes;

    @JsonProperty("CFPackageURI")
    private LinkURI CFPackageURI;
}