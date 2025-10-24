package io.port;


import java.util.List;


import io.port.config.McpConfiguration;
import io.port.service.BlueprintService;
import io.port.service.McpService;
import io.port.service.PortEntityService;
import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

@ApplicationScoped
public class ToolScanner {

    @Inject
    BlueprintService blueprintService;

    @Inject
    McpService mcpService;

    @Inject
    PortEntityService portEntityService;

    @Inject
    McpConfiguration config;

    public void init(@Observes StartupEvent ev) {
        Log.info("Initializing Port MCP Metadata Exporter...");
        try {
            blueprintService.initializeBlueprints();
            mcpService.initialize();
            Log.info("Initialization completed successfully");
        } catch (Exception e) {
            Log.error("Failed to initialize application", e);
            throw new RuntimeException("Application initialization failed", e);
        }
    }

    @Scheduled(every = "2m", delayed = "10s")
    public void scanTools() {
        Log.debug("Starting tool scan...");
        scanToolsSync();
    }

    private void scanToolsSync() {
        try {
            List<String> toolRelations = mcpService.scanAndProcessTools();
            portEntityService.createOrUpdateMcpServerEntity(toolRelations);
            Log.infof("Tool scan completed successfully. Found %d tools", toolRelations.size());
        } catch (Exception e) {
            Log.error("Failed to scan tools", e);
        }
    }
}
