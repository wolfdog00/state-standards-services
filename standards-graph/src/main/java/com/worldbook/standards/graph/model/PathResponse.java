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
public class PathResponse {
    private String state;
    private String leafId;
    private List<StandardNode> path;
    private String flatPath;
}