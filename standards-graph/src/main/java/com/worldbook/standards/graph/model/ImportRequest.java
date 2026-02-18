package com.worldbook.standards.graph.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportRequest {
    private String state;
    private String filename; // Optional: defaults to {STATE}_STANDARDS_JSON.json
}