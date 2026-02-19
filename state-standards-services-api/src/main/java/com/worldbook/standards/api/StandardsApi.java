package com.worldbook.standards.api;

import com.worldbook.standards.dto.*;
import io.swagger.annotations.*;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/standards")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Api(value = "Standards", description = "Standards management and concept extraction")
public interface StandardsApi {

    @POST
    @Path("/import")
    @ApiOperation(value = "Import standards from S3 to Neptune",
                  notes = "Starts async import of standards for a state",
                  response = ImportResponse.class)
    @ApiResponses({
        @ApiResponse(code = 202, message = "Import started", response = ImportResponse.class),
        @ApiResponse(code = 400, message = "Invalid request")
    })
    ImportResponse importStandards(
        @ApiParam(value = "Import options") ImportRequest request
    );

    @GET
    @Path("/{state}/leaves")
    @ApiOperation(value = "Get all leaf nodes for a state",
                  response = LeavesResponse.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "Leaf nodes retrieved", response = LeavesResponse.class),
        @ApiResponse(code = 404, message = "State not found")
    })
    LeavesResponse getLeaves(
        @ApiParam(value = "State code", required = true, example = "georgia")
        @PathParam("state") String state
    );

    @GET
    @Path("/{state}/leaves/{leafId}/path")
    @ApiOperation(value = "Get path from leaf node to root",
                  response = PathResponse.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "Path retrieved", response = PathResponse.class),
        @ApiResponse(code = 404, message = "Leaf or state not found")
    })
    PathResponse getPath(
        @ApiParam(value = "State code", required = true, example = "georgia")
        @PathParam("state") String state,
        @ApiParam(value = "Leaf node identifier", required = true)
        @PathParam("leafId") String leafId
    );

    @POST
    @Path("/{state}/concepts/extract")
    @ApiOperation(value = "Extract concepts for standards",
                  notes = "Starts async concept extraction for all leaf standards in a state using Claude/Bedrock",
                  response = ConceptExtractionResponse.class)
    @ApiResponses({
        @ApiResponse(code = 202, message = "Extraction started", response = ConceptExtractionResponse.class),
        @ApiResponse(code = 400, message = "Invalid request"),
        @ApiResponse(code = 404, message = "State not found in Neptune")
    })
    ConceptExtractionResponse extractConcepts(
        @ApiParam(value = "State code", required = true, example = "georgia")
        @PathParam("state") String state,
        @ApiParam(value = "Extraction options")
        ConceptExtractionRequest request
    );
}
