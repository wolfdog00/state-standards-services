package com.worldbook.standards.dto;

import com.worldbook.standards.model.StandardNode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Response containing leaf nodes for a state")
public class LeavesResponse {
    @ApiModelProperty(value = "State code", example = "georgia")
    private String state;

    @ApiModelProperty(value = "Number of leaf nodes")
    private Integer count;

    @ApiModelProperty(value = "List of leaf standard nodes")
    private List<StandardNode> leaves;
}
