package io.port.service;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


import dev.langchain4j.agent.tool.ToolSpecification;
import io.port.config.McpConfiguration;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.service.tool.ToolProvider;
import dev.langchain4j.service.tool.ToolProviderResult;
import io.port.service.exception.McpConnectionException;
import io.quarkus.logging.Log;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class McpService {

    @Inject
    McpConfiguration config;

    @Inject
    ToolSpecificationProcessor toolSpecificationProcessor;

    private volatile McpTransport mcpTransport;
    private volatile McpClient mcpClient;
    private volatile boolean isInitialized = false;
    
    // Cache for tool specifications to avoid unnecessary updates
    private final Map<String, ToolSpecificationCache> toolCache = new ConcurrentHashMap<>();
    
    public void initialize() {
        Log.info("Initializing MCP service...");
        try {
            createMcpConnection();
            isInitialized = true;
            Log.info("MCP service initialized successfully");
        } catch (Exception e) {
            Log.error("Failed to initialize MCP service", e);
            throw new McpConnectionException("MCP service initialization failed", e);
        }
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    public List<String> scanAndProcessTools() {
        if (!isInitialized) {
            initialize();
        }

        try {
            List<String> relations = new ArrayList<>();
            ToolProvider toolProvider = createToolProvider();
            ToolProviderResult toolProviderResult = toolProvider.provideTools(null);

            toolProviderResult.tools().keySet().forEach(toolSpec -> {
                String relation = toolSpecificationProcessor.processToolSpecification(toolSpec, config.getMcpServerName());
                if (relation != null) {
                    relations.add(relation);
                }
            });

            Log.infof("Processed %d tools from MCP server", relations.size());
            return relations;
            
        } catch (Exception e) {
            Log.error("Failed to scan and process tools", e);
            // Try to reinitialize connection on failure
            reinitializeConnection();
            throw new McpConnectionException("Tool scanning failed", e);
        }
    }

    public boolean isToolSpecificationChanged(ToolSpecification toolSpec) {
        String toolId = generateToolId(toolSpec);
        ToolSpecificationCache cached = toolCache.get(toolId);
        
        if (cached == null) {
            // New tool
            toolCache.put(toolId, new ToolSpecificationCache(toolSpec));
            return true;
        }
        
        // Check if tool has changed
        boolean changed = !cached.matches(toolSpec);
        if (changed) {
            toolCache.put(toolId, new ToolSpecificationCache(toolSpec));
        }
        
        return changed;
    }

    private void createMcpConnection() {
        if (mcpTransport != null) {
            closeMcpConnection();
        }

        mcpTransport = createMcpTransport();
        mcpClient = createMcpClient(mcpTransport);
        Log.info("MCP connection established");
    }

    private void reinitializeConnection() {
        Log.warn("Reinitializing MCP connection due to failure");
        try {
            createMcpConnection();
        } catch (Exception e) {
            Log.error("Failed to reinitialize MCP connection", e);
            isInitialized = false;
        }
    }

    private McpTransport createMcpTransport() {
        if (config.isStdioTransport()) {
            return new StdioMcpTransport.Builder()
                    .command(config.getParsedMcpServerCommand())
                    .environment(config.getMcpEnvironmentVariables())
                    .build();
        }
        
        return new HttpMcpTransport.Builder()
                .sseUrl(config.mcpServerUrl.get())
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    private McpClient createMcpClient(McpTransport transport) {
        return new DefaultMcpClient.Builder()
                .transport(transport)
                .toolExecutionTimeout(Duration.ofSeconds(config.toolExecutionTimeoutSeconds))
                .build();
    }

    private ToolProvider createToolProvider() {
        return McpToolProvider.builder()
                .mcpClients(List.of(mcpClient))
                .build();
    }

    private String generateToolId(ToolSpecification toolSpec) {
        return config.mcpServerName.replace(" ", "_") + "_" + toolSpec.name();
    }

    @PreDestroy
    public void cleanup() {
        closeMcpConnection();
    }

    private void closeMcpConnection() {
        if (mcpTransport != null) {
            try {
                mcpTransport.close();
                Log.debug("MCP transport closed");
            } catch (IOException e) {
                Log.error("Failed to close MCP transport", e);
            } finally {
                mcpTransport = null;
                mcpClient = null;
            }
        }
    }

    // Inner class for caching tool specifications
    private static class ToolSpecificationCache {
        private final String name;
        private final String description;
        private final Map<String, Object> parameters;
        private final LocalDateTime lastUpdated;

        public ToolSpecificationCache(ToolSpecification toolSpec) {
            this.name = toolSpec.name();
            this.description = toolSpec.description();
            this.parameters = new HashMap<>(toolSpec.parameters().properties());
            this.lastUpdated = LocalDateTime.now();
        }

        public boolean matches(ToolSpecification toolSpec) {
            return name.equals(toolSpec.name()) &&
                   description.equals(toolSpec.description()) &&
                   parameters.equals(toolSpec.parameters().properties());
        }
    }
} 