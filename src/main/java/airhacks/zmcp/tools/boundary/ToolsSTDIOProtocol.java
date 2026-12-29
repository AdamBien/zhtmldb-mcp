package airhacks.zmcp.tools.boundary;


import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.entity.ErrorResponses;
import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.router.control.RequestHandler;
import airhacks.zmcp.router.entity.Capability;
import airhacks.zmcp.router.entity.MCPRequest;
import airhacks.zmcp.tools.entity.ToolExecutionResult;
import airhacks.zmcp.tools.control.ToolLocator;
import airhacks.zmcp.tools.entity.ToolsMethods;
import airhacks.zmcp.tools.entity.ToolsResponses;
import airhacks.zmcp.tools.entity.ToolsResposeContent;

/**
 * https://modelcontextprotocol.io/specification/2025-03-26/server/tools#user-interaction-model
 */
public class ToolsSTDIOProtocol implements RequestHandler {

    @Override
    public Optional<JSONObject> handleRequest(MCPRequest request) {
        Log.info("Processing request: " + request);
        var method = request.method();
        var id = request.id();
        var json = request.json();

        try {

            var optionalProtocol = ToolsMethods.fromString(method);
            if (optionalProtocol.isEmpty()) {
                Log.info("ToolsSTDIOProtocol is not responsible for: " + method);
                return Optional.empty();
            }
            var protocol = optionalProtocol.get();
            return Optional.of(switch (protocol) {
                case TOOLS_LIST -> handleListTools(id);
                case TOOLS_CALL -> handleInvokeTool(id, json);
            });
        } catch (IllegalArgumentException e) {
            Log.error("Invalid params: " + e);
            return Optional.of(ErrorResponses.invalidParams(id, "Invalid params: " + e.getMessage()));
        } catch (Exception e) {
            Log.error("Error handling request: " + e);
            return Optional.of(ErrorResponses.internalError(id, e.getMessage()));
        }
    }

    /*
     * https://modelcontextprotocol.io/specification/2025-03-26/server/tools#calling-tools
     */
    JSONObject handleInvokeTool(Object id, JSONObject json) {
        var params = json.getJSONObject("params");
        var toolName = params.getString("name");
        var arguments = toolArguments(params);
        return executeTool(id, toolName, arguments);
    }

    static Map<String,Object> toolArguments(JSONObject params){
        var arguments = params.optJSONObject("arguments", new JSONObject());
        return arguments.toMap();
    }

    JSONObject executeTool(Object id, String toolName, Map<String,Object> arguments) {
        var toolInstance = ToolLocator.findTool(toolName);
        if (toolInstance.isEmpty()) {
            Log.error("Tool not found: " + toolName);
            return ErrorResponses.invalidParams(id, "Tool not found: " + toolName);
        }
        Log.info("tool found: " + toolName);
        var result = toolInstance.get().use(arguments);
        if (result.missingContent()) {
            Log.error("Error calling tool: " + toolName);
            return ErrorResponses.internalError(id, "no content returned by tool: " + toolName);
        }
        Log.info("tools successfully called: " + toolName);
        return toolCallResponse(id, result);
    }

    static JSONObject toolCallResponse(Object id, ToolExecutionResult result) {
        var content = result.content();
        var responseContent = result.error() ? ToolsResposeContent.error(content) : ToolsResposeContent.text(content);
        return ToolsResponses.toolCallTextContent(id, responseContent);
    }

    JSONObject handleListTools(Object id) {
        var tools = ToolLocator.all();
        Log.info("tools found: " + tools.size());
        return ToolsResponses.listTools(id, tools);
    }

    @Override
    public Optional<Capability> capability() {
        return Optional.of(Capability.of("tools", true));
    }

}
