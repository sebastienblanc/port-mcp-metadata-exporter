package io.port.service;

import java.io.File;
import java.io.IOException;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.port.client.PortClient;
import io.port.client.model.CreateBlueprintRequest;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class BlueprintService {

    @RestClient
    PortClient portClient;
    
    @Inject
    AiGovernanceService aiGovernanceService;

    private static final String MCP_SERVER_BLUEPRINT = "blueprints/MCP_server.json";
    private static final String MCP_TOOL_SPEC_BLUEPRINT = "blueprints/MCP_tool_spec.json";
    private static final String AI_APPLICATION_BLUEPRINT = "blueprints/AI_application.json";
    private static final String MCP_PROMPT_SPEC_BLUEPRINT = "blueprints/MCP_prompt_spec.json";

    public void initializeBlueprints() throws IOException {
        Log.info("Initializing Port blueprints...");
        
        // Create core MCP blueprints
        createBlueprintFromFile(MCP_TOOL_SPEC_BLUEPRINT, "MCP Tool Specification Blueprint");
        createBlueprintFromFile(MCP_SERVER_BLUEPRINT, "MCP Server Blueprint");
        createBlueprintFromFile(MCP_PROMPT_SPEC_BLUEPRINT, "MCP Prompt Specification Blueprint");
        
        // Create AI governance blueprints if they don't exist
        createBlueprintFromFile(AI_APPLICATION_BLUEPRINT, "AI Application Blueprint");
        
        Log.info("Blueprint initialization completed");
        
        // Create sample AI governance data
        aiGovernanceService.createSampleAiGovernanceData();
    }

    private void createBlueprintFromFile(String resourcePath, String blueprintName) throws IOException {
        try {
            File blueprintFile = new File(getClass().getClassLoader().getResource(resourcePath).getFile());
            CreateBlueprintRequest request = CreateBlueprintRequest.builder()
                    .fromJsonFile(blueprintFile)
                    .build();
            
            portClient.createBlueprint(request);
            Log.infof("Created blueprint: %s", blueprintName);
            
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == Response.Status.CONFLICT.getStatusCode()) {
                Log.debugf("Blueprint already exists: %s", blueprintName);
            } else {
                Log.errorf("Failed to create blueprint: %s - Status: %d", blueprintName, e.getResponse().getStatus());
                throw e;
            }
        }
    }
} 