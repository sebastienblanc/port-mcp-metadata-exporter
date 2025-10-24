package io.port.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class McpConfiguration {

    // Port Configuration
    @ConfigProperty(name = "port.client.client-id")
    public String portClientId;

    @ConfigProperty(name = "port.client.client-secret")
    public String portClientSecret;

    @ConfigProperty(name = "port.region", defaultValue = "EU")
    public String portRegion;

    // MCP Server Configuration
    @ConfigProperty(name = "mcp.server.url")
    public Optional<String> mcpServerUrl;

    @ConfigProperty(name = "mcp.server.command")
    public Optional<String> mcpServerCommand;

    @ConfigProperty(name = "mcp.server.name")
    public String mcpServerName;

    // MCP Connection Configuration
    @ConfigProperty(name = "mcp.connection.timeout.seconds", defaultValue = "10")
    public int connectionTimeoutSeconds;

    @ConfigProperty(name = "mcp.tool.execution.timeout.seconds", defaultValue = "30")
    public int toolExecutionTimeoutSeconds;

    @ConfigProperty(name = "scanner.timeout.seconds", defaultValue = "30")
    public int scannerTimeoutSeconds;

    public Map<String, String> getMcpEnvironmentVariables() {
        return Map.of(
                "PORT_CLIENT_ID", portClientId,
                "PORT_CLIENT_SECRET", portClientSecret,
                "PORT_REGION", portRegion,
                "PORT_LOG_LEVEL", "INFO"
        );
    }

    public List<String> getParsedMcpServerCommand() {
        if (mcpServerCommand.isPresent() && !mcpServerCommand.get().trim().isEmpty()) {
            return Arrays.asList(mcpServerCommand.get().split(","));
        }
        return Collections.emptyList();
    }

    public boolean isStdioTransport() {
        return mcpServerCommand.isPresent() && !mcpServerCommand.get().trim().isEmpty();
    }

    public boolean isHttpTransport() {
        return mcpServerUrl.isPresent() && !mcpServerUrl.get().isEmpty();
    }

    public String getMcpServerName() {
        return mcpServerName;
    }

} 