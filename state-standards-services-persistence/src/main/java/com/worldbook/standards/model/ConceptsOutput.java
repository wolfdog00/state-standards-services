package com.worldbook.standards.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConceptsOutput {
    private String sourceFile;
    private String generatedAt;   // ISO-8601
    private String model;
    private String promptVersion;
    private int totalProcessed;
    private int successCount;
    private int failureCount;
    private List<ConceptResult> concepts;
}
