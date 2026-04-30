package com.modern.credit.resource;

import com.modern.credit.model.ApprovalDecision;
import com.modern.credit.model.LoanApplication;
import com.modern.credit.service.CreditApprovalService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

/**
 * REST API Resource for Credit Approval
 * Clean REST endpoint with OpenAPI documentation
 */
@Path("/api/v1/credit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Credit Approval", description = "Credit approval operations")
public class CreditApprovalResource {
    
    private static final Logger LOG = Logger.getLogger(CreditApprovalResource.class);
    
    @Inject
    CreditApprovalService approvalService;
    
    @POST
    @Path("/approve")
    @Operation(
        summary = "Evaluate loan application",
        description = "Evaluates a loan application against business rules and returns approval decision"
    )
    @APIResponse(
        responseCode = "200",
        description = "Application evaluated successfully",
        content = @Content(schema = @Schema(implementation = ApprovalDecision.class))
    )
    @APIResponse(
        responseCode = "400",
        description = "Invalid application data"
    )
    @APIResponse(
        responseCode = "500",
        description = "Internal server error"
    )
    public Response evaluateApplication(@Valid LoanApplication application) {
        LOG.infof("Received application request for applicant: %s", application.applicantId());
        
        try {
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            // Return 200 for both approved and rejected (business decision, not error)
            return Response.ok(decision).build();
            
        } catch (Exception e) {
            LOG.errorf(e, "Error evaluating application for applicant: %s", application.applicantId());
            return Response.serverError()
                .entity(new ErrorResponse("Internal error processing application"))
                .build();
        }
    }
    
    @GET
    @Path("/health")
    @Operation(
        summary = "Health check",
        description = "Simple health check endpoint"
    )
    public Response health() {
        return Response.ok(new HealthResponse("UP", "Credit Approval Service is running")).build();
    }
    
    // Response DTOs
    record ErrorResponse(String message) {}
    record HealthResponse(String status, String message) {}
}

// Made with Bob
