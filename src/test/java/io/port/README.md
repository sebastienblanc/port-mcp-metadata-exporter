# Test Documentation

## Overview
This document describes the comprehensive test suite for the Port MCP Metadata Exporter project.

## Test Structure

### Unit Tests

#### `BlueprintServiceTest`
- **Purpose**: Tests the blueprint initialization logic
- **Coverage**: 
  - Successful blueprint creation
  - Handling of conflict errors (409)
  - Handling of other HTTP errors
  - IOException scenarios

#### `ToolSpecificationProcessorTest`
- **Purpose**: Tests tool specification processing logic
- **Coverage**:
  - Entity exists (update scenario)
  - Entity doesn't exist (create scenario) 
  - Null description handling
  - Server error handling
  - Parameter schema processing

#### `McpHealthCheckTest`
- **Purpose**: Tests health check functionality
- **Coverage**:
  - Service initialized (UP status)
  - Service not initialized (DOWN status)
  - Exception handling (DOWN with error)
  - Proper response data structure

#### `McpConfigurationTest`
- **Purpose**: Tests configuration class functionality
- **Coverage**:
  - Environment variable mapping
  - Transport type detection (HTTP vs Stdio)
  - Optional value handling
  - Default value behaviors

### Integration Tests

#### `ToolScannerIntegrationTest`
- **Purpose**: Tests the main orchestration logic
- **Coverage**:
  - Successful initialization flow
  - Error handling during initialization
  - Tool scanning success scenarios
  - MCP service failure handling
  - Async configuration validation

#### `HealthEndpointTest`
- **Purpose**: Tests health endpoint accessibility
- **Coverage**:
  - Health endpoint response
  - Readiness probe
  - Liveness probe
  - Response structure validation

## Test Configuration

### `application-test.properties`
- Overrides configuration for test environment
- Disables scheduling during tests
- Sets appropriate timeouts for testing
- Configures test-specific values

### Test Dependencies
- **JUnit 5**: Core testing framework
- **Mockito**: Mocking framework for dependencies
- **RestAssured**: API testing for health endpoints
- **Quarkus Test**: Integration with Quarkus test framework

## Running Tests

### Unit Tests Only
```bash
mvn test
```

### All Tests (Unit + Integration)
```bash
mvn verify
```

### Specific Test Class
```bash
mvn test -Dtest=BlueprintServiceTest
```

### With Coverage Report
```bash
mvn clean test jacoco:report
```

## Test Coverage Goals

- **Service Layer**: 95%+ coverage
- **Configuration**: 100% coverage
- **Health Checks**: 100% coverage
- **Integration Flows**: 85%+ coverage

## Mocking Strategy

- **External Dependencies**: Always mocked (PortClient, MCP connections)
- **Internal Services**: Mocked in integration tests, real in unit tests
- **Configuration**: Mocked with realistic test values
- **Time-based Operations**: Mocked to avoid flakiness

## Test Data

- **Tool Specifications**: Simplified JSON schemas for testing
- **Configuration Values**: Realistic but safe test values
- **Error Scenarios**: Comprehensive HTTP status codes and exceptions

## Continuous Integration

These tests are designed to:
- Run quickly (< 30 seconds total)
- Be deterministic (no flaky tests)
- Provide clear failure messages
- Work in containerized environments
- Support parallel execution

## Future Enhancements

1. **Contract Testing**: Add Pact tests for MCP protocol
2. **Performance Testing**: Add load tests for tool scanning
3. **Chaos Testing**: Add failure injection tests
4. **Security Testing**: Add authentication/authorization tests 