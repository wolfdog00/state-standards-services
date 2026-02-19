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
@ApiModel(description = "Response containing the path from a leaf node to root")
public class PathResponse {
    @ApiModelProperty(value = "State code", example = "georgia")
    private String state;

    @ApiModelProperty(value = "Leaf node identifier")
    private String leafId;

    @ApiModelProperty(value = "Ordered path from leaf to root")
    private List<StandardNode> path;

    @ApiModelProperty(value = "Flat path string", example = "ELAGSE1.1 > ELAGSE1 > ELAGSE")
    private String flatPath;
}
