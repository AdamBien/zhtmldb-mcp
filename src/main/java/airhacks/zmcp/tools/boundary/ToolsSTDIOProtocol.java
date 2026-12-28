package airhacks.zmcp.tools.boundary;


import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.control.MessageSender;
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

    MessageSender messageSender;

    public ToolsSTDIOProtocol() {
        this.messageSender = new MessageSender();
    }

    @Override
    public boolean handleRequest(MCPRequest request) {
        Log.info("Processing request: " + request);
        var method = request.method();
        var id = request.id();
        var json = request.json();

        try {

            var optionalProtocol = ToolsMethods.fromString(method);
            if (optionalProtocol.isEmpty()) {
                Log.info("ToolsSTDIOProtocol is not responsible for: " + method);
                return false;
            }
            var protocol = optionalProtocol.get();
            switch (protocol) {
                case TOOLS_LIST -> handleListTools(id);
                case TOOLS_CALL -> handleInvokeTool(id, json);
            }
        } catch (IllegalArgumentException e) {
            Log.error("Invalid params: " + e);
            messageSender.sendInvalidParams(id, "Invalid params: " + e.getMessage());
        } catch (Exception e) {
            Log.error("Error handling request: " + e);
            messageSender.sendInternalError(id, e.getMessage());
        }
        return true;

    }

    /*
     * https://modelcontextprotocol.io/specification/2025-03-26/server/tools#calling-tools
     */
    private void handleInvokeTool(Object id, JSONObject json) {
        var params = json.getJSONObject("params");
        var toolName = params.getString("name");
        var arguments = toolArguments(params);
        var result = executeTool(id, toolName, arguments);
        if (result.isEmpty()) {
            return;
        }
        var callResult = result.get();
        var content = callResult.content();
        var responseContent = callResult.error() ? ToolsResposeContent.error(content) : ToolsResposeContent.text(content);
        var response =  ToolsResponses.toolCallTextContent(id, responseContent);
        messageSender.send(response);
    }

    static Map<String,Object> toolArguments(JSONObject params){
        var arguments = params.optJSONObject("arguments", new JSONObject());
        return arguments.toMap();
    }

    Optional<ToolExecutionResult> executeTool(Object id,String toolName, Map<String,Object> arguments) {
        var toolInstance = ToolLocator.findTool(toolName);
        if (toolInstance.isEmpty()) {
            Log.error("Tool not found: " + toolName);
            messageSender.sendInvalidParams(id, "Tool not found: " + toolName);
            return Optional.empty();
        }
        Log.info("tool found: " + toolName);
        var result = toolInstance.get().use(arguments);
        if (result.missingContent()) {
            Log.error("Error calling tool: " + toolName);
            messageSender.sendInternalError(id, "no content returned by tool: " + toolName);
            return Optional.empty();
        }
        Log.info("tools successfully called: " + toolName);
        return Optional.of(result);
    }

    void handleListTools(Object id) {
        var tools = ToolLocator.all();
        Log.info("tools found: " + tools.size());
        var response = ToolsResponses.listTools(id, tools);
        messageSender.send(response);
    }

    @Override
    public Optional<Capability> capability() {
        return Optional.of(Capability.of("tools", true));
    }

}
