import airhacks.zmcp.configuration.control.ZCfg;
import airhacks.zmcp.tools.control.ToolLocator;
import airhacks.zmcp.tools.entity.ToolInstance;
import airhacks.zmcp.tools.entity.ToolSpec;

void main() throws IOException {
    ZCfg.load("zmcp-test");
    specBecomesJSON();
    missingInputSchemaIsReplacedByDefault();
    toolWithoutSpecIsIgnored();
    registeredToolsAreFound();
}

void specBecomesJSON() {
    var echo = ToolLocator.toolInstance(new EchoCall()).orElseThrow();
    JSONAssertions.assertEquals(echo.toJson(), """
            {
                "name": "echo",
                "description": "Echo the input, useful for testing",
                "inputSchema": {
                    "type": "object",
                    "properties": {
                        "input": {
                            "type": "string"
                        }
                    },
                    "required": ["input"]
                }
            }""");
}

void missingInputSchemaIsReplacedByDefault() {
    var error = ToolLocator.toolInstance(new ExceptionalCall()).orElseThrow();
    JSONAssertions.assertEquals(error.inputSchema(), ToolSpec.defaultInputSchema());
}

void toolWithoutSpecIsIgnored() {
    var tool = ToolLocator.toolInstance(_ -> Map.of());
    assert tool.isEmpty() : "expected no tool but got " + tool;
}

void registeredToolsAreFound() throws IOException {
    TestTools.register();
    var names = ToolLocator.all().stream().map(ToolInstance::name).toList();
    assert names.containsAll(List.of("echo", "error")) : "expected echo and error but got " + names;
}
