package com.worldbook.standards.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConceptResult {
    private String standardId;
    private String code;
    private String concept;      // Normalized concept from Claude (null on failure)
    private String description;  // Original standard description
    private String error;        // Non-null only if extraction failed
}
