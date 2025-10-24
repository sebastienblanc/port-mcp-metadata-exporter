package io.port.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import io.port.client.PortClient;
import io.port.client.model.CreateEntityRequest;
import io.port.client.model.UpdateEntityRequest;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class ToolSpecificationProcessorTest {

    @Mock
    PortClient portClient;

    @InjectMocks
    ToolSpecificationProcessor processor;

    private ToolSpecification toolSpec;
    private final String serverName = "Test Server";

    @BeforeEach
    void setUp() {
        JsonStringSchema paramSchema = JsonStringSchema.builder()
                .description("Test parameter")
                .build();
        
        JsonObjectSchema parameterSchema = JsonObjectSchema.builder()
                .addProperty("testParam", paramSchema)
                .build();

        toolSpec = ToolSpecification.builder()
                .name("test-tool")
                .description("Test tool description")
                .parameters(parameterSchema)
                .build();
    }

    @Test
    void testProcessToolSpecification_EntityExists() {
        // Given - entity exists, will be updated
        when(portClient.getEntity(eq("mcp_tool_specification"), eq("Test_Server_test-tool")))
                .thenReturn(null); // Just need to not throw exception

        // When
        String result = processor.processToolSpecification(toolSpec, serverName);

        // Then
        assertNull(result); // Returns null when updating existing entity
        verify(portClient).updateEntity(eq("mcp_tool_specification"), eq("Test_Server_test-tool"), any(UpdateEntityRequest.class));
    }

    @Test
    void testProcessToolSpecification_EntityNotExists() {
        // Given - entity doesn't exist, will be created
        WebApplicationException notFound = new WebApplicationException(
                Response.status(Response.Status.NOT_FOUND).build()
        );
        when(portClient.getEntity(eq("mcp_tool_specification"), eq("Test_Server_test-tool")))
                .thenThrow(notFound);

        // When
        String result = processor.processToolSpecification(toolSpec, serverName);

        // Then
        assertEquals("Test_Server_test-tool", result);
        verify(portClient).createEntity(eq("mcp_tool_specification"), any(CreateEntityRequest.class));
    }

    @Test
    void testProcessToolSpecification_WithNullDescription() {
        // Given
        JsonObjectSchema parameterSchema = JsonObjectSchema.builder()
                .build();

        ToolSpecification nullDescTool = ToolSpecification.builder()
                .name("null-desc-tool")
                .description(null)
                .parameters(parameterSchema)
                .build();

        WebApplicationException notFound = new WebApplicationException(
                Response.status(Response.Status.NOT_FOUND).build()
        );
        when(portClient.getEntity(eq("mcp_tool_specification"), eq("Test_Server_null-desc-tool")))
                .thenThrow(notFound);

        // When
        String result = processor.processToolSpecification(nullDescTool, serverName);

        // Then
        assertEquals("Test_Server_null-desc-tool", result);
    }

    @Test
    void testProcessToolSpecification_ServerError() {
        // Given
        WebApplicationException serverError = new WebApplicationException(
                Response.status(Response.Status.INTERNAL_SERVER_ERROR).build()
        );
        when(portClient.getEntity(eq("mcp_tool_specification"), eq("Test_Server_test-tool")))
                .thenThrow(serverError);

        // When & Then
        org.junit.jupiter.api.Assertions.assertThrows(WebApplicationException.class, () -> 
                processor.processToolSpecification(toolSpec, serverName));
    }
} 