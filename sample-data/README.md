# Sample Data: MCP Servers and Tool Specifications

This folder contains example entities for the `mcp_server` and `mcp_tool_specification` blueprints.

Each server JSON defines one `mcp_server` entity with a `tools` relation listing the identifiers of its tool specs.
Each tools JSON defines multiple `mcp_tool_specification` entities.

Entity JSON structure:

- Server file (blueprint: `mcp_server`):
  - `entity.identifier`: server identifier (e.g., `GitHub_MCP_Server`)
  - `entity.title`: human-readable name
  - `entity.properties`: `endpoint`, `status`, `command`
  - `entity.relations.tools`: array of tool spec identifiers

- Tools file (blueprint: `mcp_tool_specification`):
  - `entities[]`: list of tool spec entities
    - `identifier`: `<ServerIdentifier>_<ToolName>`
    - `title`: tool name
    - `properties`: `name`, `description`, `parameters`, `ai_category`, `risk_classification`, `data_access_level`, `last_governance_review`

Note: These JSON files are examples to illustrate the expected payload shape if creating entities via the Port API. If you want to import them programmatically, iterate over the files and POST each `entity` or each item in `entities` to your Port instance using the Entities API, under the matching blueprint. 