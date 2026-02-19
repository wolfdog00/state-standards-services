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
@ApiModel(description = "Request to import standards from S3 to Neptune")
public class ImportRequest {
    @ApiModelProperty(value = "State code", required = true, example = "georgia")
    private String state;

    @ApiModelProperty(value = "S3 filename override", example = "GEORGIA_STANDARDS_JSON.json")
    private String filename; // Optional: defaults to {STATE}_STANDARDS_JSON.json
}