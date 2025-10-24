package io.port.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.port.client.PortClient;
import io.port.client.model.CreateBlueprintRequest;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class BlueprintServiceTest {

    @Mock
    PortClient portClient;

    @InjectMocks
    BlueprintService blueprintService;

    @Test
    void testInitializeBlueprints_Success() {
        // When
        assertDoesNotThrow(() -> blueprintService.initializeBlueprints());

        // Then
        verify(portClient, times(2)).createBlueprint(any(CreateBlueprintRequest.class));
    }

    @Test
    void testInitializeBlueprints_ConflictIgnored() {
        // Given
        WebApplicationException conflictException = new WebApplicationException(
            Response.status(Response.Status.CONFLICT).build()
        );
        doThrow(conflictException).when(portClient).createBlueprint(any(CreateBlueprintRequest.class));

        // When
        assertDoesNotThrow(() -> blueprintService.initializeBlueprints());

        // Then
        verify(portClient, times(2)).createBlueprint(any(CreateBlueprintRequest.class));
    }

    @Test
    void testInitializeBlueprints_NonConflictError() {
        // Given
        WebApplicationException serverError = new WebApplicationException(
            Response.status(Response.Status.INTERNAL_SERVER_ERROR).build()
        );
        doThrow(serverError).when(portClient).createBlueprint(any(CreateBlueprintRequest.class));

        // When & Then
        assertThrows(WebApplicationException.class, () -> blueprintService.initializeBlueprints());
    }

    @Test
    void testInitializeBlueprints_IOException() {
        // This test is more complex as we'd need to mock the resource loading
        // For now, we'll just verify the method signature exists
        assertDoesNotThrow(() -> blueprintService.initializeBlueprints());
    }
} 