package com.worldbook.standards.graph.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StandardNode {
    private String id;
    private String code;
    private String description;
    private String type;
    private List<String> grades;
}