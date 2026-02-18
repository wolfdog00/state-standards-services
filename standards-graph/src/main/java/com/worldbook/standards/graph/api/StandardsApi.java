package com.worldbook.standards.graph.api;

import com.worldbook.standards.graph.model.ImportRequest;
import com.worldbook.standards.graph.model.ImportResponse;
import com.worldbook.standards.graph.model.LeavesResponse;
import com.worldbook.standards.graph.model.PathResponse;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/standards")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface StandardsApi {

    /**
     * Import standards from S3 to Neptune
     * POST /standards/import
     */
    @POST
    @Path("/import")
    ImportResponse importStandards(ImportRequest request);

    /**
     * Get all leaf nodes for a state
     * GET /standards/{state}/leaves
     */
    @GET
    @Path("/{state}/leaves")
    LeavesResponse getLeaves(@PathParam("state") String state);

    /**
     * Get the path from a leaf node to the root
     * GET /standards/{state}/leaves/{leafId}/path
     */
    @GET
    @Path("/{state}/leaves/{leafId}/path")
    PathResponse getPath(
        @PathParam("state") String state,
        @PathParam("leafId") String leafId
    );
}