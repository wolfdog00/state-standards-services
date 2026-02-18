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
public class LeavesResponse {
    private String state;
    private Integer count;
    private List<StandardNode> leaves;
}