package io.port.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class McpConfigurationTest {

    private McpConfiguration config;

    @BeforeEach
    void setUp() {
        config = new McpConfiguration();
        config.portClientId = "test-client-id";
        config.portClientSecret = "test-client-secret";
        config.portRegion = "EU";
        config.mcpServerName = "Test MCP Server";
    }

    @Test
    void testGetMcpEnvironmentVariables() {
        // When
        Map<String, String> envVars = config.getMcpEnvironmentVariables();

        // Then
        assertEquals("test-client-id", envVars.get("PORT_CLIENT_ID"));
        assertEquals("test-client-secret", envVars.get("PORT_CLIENT_SECRET"));
        assertEquals("EU", envVars.get("PORT_REGION"));
        assertEquals("INFO", envVars.get("PORT_LOG_LEVEL"));
        assertEquals(4, envVars.size());
    }

    @Test
    void testIsStdioTransport_WithCommand() {
        // Given
        config.mcpServerCommand = Optional.of("docker,run,test-image");

        // When & Then
        assertTrue(config.isStdioTransport());
    }

    @Test
    void testIsStdioTransport_WithEmptyCommand() {
        // Given
        config.mcpServerCommand = Optional.of("");

        // When & Then
        assertFalse(config.isStdioTransport());
    }

    @Test
    void testIsStdioTransport_WithNullCommand() {
        // Given
        config.mcpServerCommand = Optional.empty();

        // When & Then
        assertFalse(config.isStdioTransport());
    }

    @Test
    void testIsHttpTransport_WithUrl() {
        // Given
        config.mcpServerUrl = Optional.of("http://localhost:8080/mcp");

        // When & Then
        assertTrue(config.isHttpTransport());
    }

    @Test
    void testIsHttpTransport_WithEmptyUrl() {
        // Given
        config.mcpServerUrl = Optional.of("");

        // When & Then
        assertFalse(config.isHttpTransport());
    }

    @Test
    void testIsHttpTransport_WithNullUrl() {
        // Given
        config.mcpServerUrl = Optional.empty();

        // When & Then
        assertFalse(config.isHttpTransport());
    }

    @Test
    void testGetParsedMcpServerCommand() {
        // Given
        config.mcpServerCommand = Optional.of("docker,run,-i,test-image");

        // When
        List<String> parsed = config.getParsedMcpServerCommand();

        // Then
        assertEquals(List.of("docker", "run", "-i", "test-image"), parsed);
    }

    @Test
    void testGetParsedMcpServerCommand_Empty() {
        // Given
        config.mcpServerCommand = Optional.of("");

        // When
        List<String> parsed = config.getParsedMcpServerCommand();

        // Then
        assertTrue(parsed.isEmpty());
    }

    @Test
    void testDefaultValues() {
        // Test that default values work correctly
        McpConfiguration defaultConfig = new McpConfiguration();
        
        // These should be set by the configuration system in real usage
        // but we can test the helper methods with empty optionals
        defaultConfig.mcpServerCommand = Optional.empty();
        defaultConfig.mcpServerUrl = Optional.empty();
        
        assertFalse(defaultConfig.isStdioTransport());
        assertFalse(defaultConfig.isHttpTransport());
        assertTrue(defaultConfig.getParsedMcpServerCommand().isEmpty());
    }
} 