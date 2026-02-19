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
@ApiModel(description = "Response for standards import operation")
public class ImportResponse {
    @ApiModelProperty(value = "Unique job identifier", example = "import-georgia-1706284800000")
    private String jobId;

    @ApiModelProperty(value = "Current status", example = "processing", allowableValues = "processing,completed,failed")
    private String status;

    @ApiModelProperty(value = "Human readable message")
    private String message;

    @ApiModelProperty(value = "State being processed", example = "georgia")
    private String state;
}