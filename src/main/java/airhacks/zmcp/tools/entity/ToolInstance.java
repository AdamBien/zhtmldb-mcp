package airhacks.zmcp.tools.entity;

import java.util.Map;
import java.util.function.Function;
import org.json.JSONObject;

/// A tool together with the description the LLM chooses it by.
public record ToolInstance(Function<Map<String, Object>, Map<String, String>> tool, String name, String description, String inputSchema) {

    public ToolInstance {
        inputSchema = inputSchema == null || inputSchema.isBlank() ? ToolSpec.defaultInputSchema() : inputSchema;
    }

    public static ToolInstance of(Function<Map<String, Object>, Map<String, String>> tool, ToolSpec toolSpec) {
        return new ToolInstance(tool, toolSpec.name(), toolSpec.description(), toolSpec.inputSchema());
    }

    public ToolExecutionResult use(Map<String, Object> input) {
        var result = tool.apply(input);
        return ToolExecutionResult.of(result);
    }

    public boolean hasName(String name) {
        return this.name.equals(name);
    }

    public JSONObject toJson() {
        var jsonObject = new JSONObject();
        jsonObject.put("name", name);
        jsonObject.put("description", description);
        jsonObject.put("inputSchema", new JSONObject(inputSchema));
        return jsonObject;
    }
}
