package io.port.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.port.client.PortClient;
import io.port.client.model.CreateEntityRequest;
import io.port.client.model.UpdateEntityRequest;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PortEntityService {

    @RestClient
    PortClient portClient;

    @ConfigProperty(name = "mcp.server.url", defaultValue = "")
    String mcpServerUrl;

    @ConfigProperty(name = "mcp.server.command")
    Optional<String> mcpServerCommand;

    @ConfigProperty(name = "mcp.server.name")
    String mcpServerName;

    private static final String MCP_SERVER_BLUEPRINT = "mcp_server";

    public void createOrUpdateMcpServerEntity(List<String> toolRelations) {
        String entityId = generateMcpServerEntityId();
        Map<String, Object> properties = createMcpServerProperties();
        Map<String, Object> relations = Map.of("tools", toolRelations);

        try {
            // Try to get existing entity first
            portClient.getEntity(MCP_SERVER_BLUEPRINT, entityId);
            
            // Entity exists, update it
            UpdateEntityRequest updateRequest = UpdateEntityRequest.builder()
                    .withIdentifier(entityId)
                    .withTitle(mcpServerName)
                    .withProperties(properties)
                    .withRelations(relations)
                    .build();
                    
            portClient.updateEntity(MCP_SERVER_BLUEPRINT, entityId, updateRequest);
            Log.infof("Updated MCP server entity: %s with %d tools", mcpServerName, toolRelations.size());
            
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                // Entity doesn't exist, create it
                CreateEntityRequest createRequest = CreateEntityRequest.builder()
                        .withIdentifier(entityId)
                        .withTitle(mcpServerName)
                        .withProperties(properties)
                        .withRelations(relations)
                        .build();

                portClient.createEntity(MCP_SERVER_BLUEPRINT, createRequest);
                Log.infof("Created MCP server entity: %s with %d tools", mcpServerName, toolRelations.size());
                
            } else {
                Log.errorf("Failed to process MCP server entity %s: Status %d", 
                          mcpServerName, e.getResponse().getStatus());
                throw e;
            }
        } catch (Exception e) {
            Log.errorf(e, "Unexpected error processing MCP server entity: %s", mcpServerName);
            throw e;
        }
    }

    private Map<String, Object> createMcpServerProperties() {
        String commandString = mcpServerCommand.isPresent() && !mcpServerCommand.get().trim().isEmpty() 
                ? mcpServerCommand.get().replace(",", " ") 
                : "";
                
        return Map.of(
                "endpoint", mcpServerUrl != null ? mcpServerUrl : "",
                "command", commandString,
                "status", "stable"
        );
    }

    private String generateMcpServerEntityId() {
        return mcpServerName.replace(" ", "_");
    }
} 