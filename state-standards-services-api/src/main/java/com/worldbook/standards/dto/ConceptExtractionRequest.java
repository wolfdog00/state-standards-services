package com.worldbook.standards.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Request to extract concepts for a state")
public class ConceptExtractionRequest {
    @ApiModelProperty(value = "Prompt version to use", example = "v1")
    private String promptVersion;
}
