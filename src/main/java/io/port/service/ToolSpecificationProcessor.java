package io.port.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonNumberSchema;
import dev.langchain4j.model.chat.request.json.JsonSchemaElement;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import io.port.client.PortClient;
import io.port.client.model.CreateEntityRequest;
import io.port.client.model.Entity;
import io.port.client.model.UpdateEntityRequest;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class ToolSpecificationProcessor {

    @RestClient
    PortClient portClient;

    private static final String BLUEPRINT_NAME = "mcp_tool_specification";
    private static final String DEFAULT_DESCRIPTION = "no description";

    public String processToolSpecification(ToolSpecification toolSpec, String mcpServerName) {
        Log.debugf("Processing tool specification: %s", toolSpec.name());
        
        Map<String, String> cleanedParamProperties = cleanParamProperties(toolSpec.parameters().properties());
        Map<String, Object> properties = createToolProperties(toolSpec, cleanedParamProperties);
        
        String entityId = generateEntityId(mcpServerName, toolSpec.name());
        
        try {
            // Try to get existing entity first
            Entity entity = portClient.getEntity(BLUEPRINT_NAME, entityId);
            Log.infof("Entity: %s", entity);
            // Entity exists, update it
            UpdateEntityRequest updateRequest = UpdateEntityRequest.builder()
                    .withIdentifier(entityId)
                    .withTitle(toolSpec.name())
                    .withProperties(properties)
                    .withRelations(new HashMap<>())
                    .build();
                    
            portClient.updateEntity(BLUEPRINT_NAME, entityId, updateRequest);
            Log.debugf("Updated existing tool specification: %s", toolSpec.name());
            
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                // Entity doesn't exist, create it
                CreateEntityRequest createRequest = CreateEntityRequest.builder()
                        .withIdentifier(entityId)
                        .withTitle(toolSpec.name())
                        .withProperties(properties)
                        .withRelations(new HashMap<>())
                        .build();
                        
                portClient.createEntity(BLUEPRINT_NAME, createRequest);
                Log.debugf("Created new tool specification: %s", toolSpec.name());
                
            } else {
                Log.errorf("Failed to process tool specification %s: Status %d", 
                          toolSpec.name(), e.getResponse().getStatus());
                throw e;
            }
        } catch (Exception e) {
            Log.errorf(e, "Unexpected error processing tool specification: %s", toolSpec.name());
            throw e;
        }
        
        return entityId;
    }

    private Map<String, Object> createToolProperties(ToolSpecification toolSpec, Map<String, String> cleanedParamProperties) {
        Map<String, Object> properties = new HashMap<>();
        
        // Basic tool properties
        properties.put("name", toolSpec.name());
        properties.put("description", toolSpec.description() != null ? toolSpec.description() : DEFAULT_DESCRIPTION);
        properties.put("parameters", cleanedParamProperties);
        
        // AI Governance properties
        properties.put("ai_category", determineAiCategory(toolSpec));
        properties.put("risk_classification", determineRiskClassification(toolSpec));
        properties.put("data_access_level", determineDataAccessLevel(toolSpec));
        properties.put("last_governance_review", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        return properties;
    }

    private String determineAiCategory(ToolSpecification toolSpec) {
        String name = toolSpec.name().toLowerCase();
        String description = toolSpec.description() != null ? toolSpec.description().toLowerCase() : "";
        
        // AI category classification based on tool name and description
        if (name.contains("chat") || name.contains("generate") || name.contains("gpt") || 
            description.contains("generate") || description.contains("llm") || description.contains("ai")) {
            return "generative_ai";
        } else if (name.contains("predict") || name.contains("model") || name.contains("ml")) {
            return "ml_prediction";
        } else if (name.contains("nlp") || name.contains("text") || name.contains("language")) {
            return "nlp";
        } else if (name.contains("vision") || name.contains("image") || name.contains("visual")) {
            return "computer_vision";
        } else if (name.contains("recommend") || name.contains("suggest")) {
            return "recommendation";
        } else if (name.contains("data") || name.contains("process") || name.contains("transform")) {
            return "data_processing";
        } else if (name.contains("automate") || name.contains("execute") || name.contains("run")) {
            return "automation";
        }
        return "other";
    }

    private String determineRiskClassification(ToolSpecification toolSpec) {
        String name = toolSpec.name().toLowerCase();
        String description = toolSpec.description() != null ? toolSpec.description().toLowerCase() : "";
        
        // Risk classification based on potential impact
        if (name.contains("delete") || name.contains("remove") || name.contains("destroy") ||
            description.contains("delete") || description.contains("remove")) {
            return "critical";
        } else if (name.contains("update") || name.contains("modify") || name.contains("change") ||
                   name.contains("create") || name.contains("write") ||
                   description.contains("update") || description.contains("modify") || description.contains("create")) {
            return "high";
        } else if (name.contains("read") || name.contains("get") || name.contains("fetch") ||
                   description.contains("read") || description.contains("retrieve")) {
            return "medium";
        }
        return "low";
    }

    private String determineDataAccessLevel(ToolSpecification toolSpec) {
        String name = toolSpec.name().toLowerCase();
        String description = toolSpec.description() != null ? toolSpec.description().toLowerCase() : "";
        
        // Data access level determination
        if (name.contains("admin") || name.contains("system") || description.contains("admin")) {
            return "admin";
        } else if (name.contains("write") || name.contains("create") || name.contains("update") ||
                   name.contains("delete") || name.contains("modify") ||
                   description.contains("write") || description.contains("create") || description.contains("update")) {
            return "read_write";
        } else if (name.contains("read") || name.contains("get") || name.contains("fetch") ||
                   description.contains("read") || description.contains("retrieve")) {
            return "read_only";
        }
        return "none";
    }

    private Map<String, String> cleanParamProperties(Map<String, JsonSchemaElement> properties) {
        Map<String, String> cleanedProperties = new HashMap<>();
        for (Map.Entry<String, JsonSchemaElement> entry : properties.entrySet()) {
            String key = entry.getKey();
            JsonSchemaElement element = entry.getValue();
            
            if (element instanceof JsonStringSchema stringSchema) {
                cleanedProperties.put(key, stringSchema.description() != null ? 
                    stringSchema.description() : "String parameter");
            } else if (element instanceof JsonNumberSchema numberSchema) {
                cleanedProperties.put(key, numberSchema.description() != null ? 
                    numberSchema.description() : "Number parameter");
            } else {
                cleanedProperties.put(key, "Parameter of type: " + element.getClass().getSimpleName());
            }
        }
        return cleanedProperties;
    }

    private String generateEntityId(String mcpServerName, String toolName) {
        return mcpServerName.replace(" ", "_") + "_" + toolName;
    }
} 