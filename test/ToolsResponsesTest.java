import airhacks.zmcp.tools.entity.ToolInstance;
import airhacks.zmcp.tools.entity.ToolSpec;
import airhacks.zmcp.tools.entity.ToolsResponses;
import airhacks.zmcp.tools.entity.ToolsResposeContent;

String DEFAULT_INPUT_SCHEMA = """
        {"type": "object", "properties": {"input": {"type": "string"}}, "required": ["input"]}""";

void main() {
    JSONAssertions.assertEquals(ToolsResposeContent.text("Hello, world!").toJson(), """
            {"type": "text", "text": "Hello, world!"}""");

    JSONAssertions.assertEquals(ToolsResponses.toolCallTextContent(1, ToolsResposeContent.text("hey, duke")), """
            {
                "jsonrpc": "2.0",
                "id": 1,
                "result": {
                    "isError": false,
                    "content": [{"text": "hey, duke", "type": "text"}]
                }
            }""");

    listTools(42, "");
    listTools(123, listed("singleTool"), tool("singleTool"));
    listTools(1, listed("echo") + "," + listed("error"), tool("echo"), tool("error"));
}

void listTools(int id, String expectedTools, ToolInstance... tools) {
    JSONAssertions.assertEquals(ToolsResponses.listTools(id, List.of(tools)), """
            {"jsonrpc": "2.0", "id": %d, "result": {"tools": [%s]}}""".formatted(id, expectedTools));
}

ToolInstance tool(String name) {
    return new ToolInstance(_ -> Map.of(), name, "for testing", ToolSpec.defaultInputSchema());
}

String listed(String name) {
    return """
            {"name": "%s", "description": "for testing", "inputSchema": %s}""".formatted(name, DEFAULT_INPUT_SCHEMA);
}
