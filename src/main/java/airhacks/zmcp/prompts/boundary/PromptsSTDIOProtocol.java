package airhacks.zmcp.prompts.boundary;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.control.MessageSender;
import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.prompts.control.PromptLoader;
import airhacks.zmcp.prompts.control.PromptSource;
import airhacks.zmcp.prompts.entity.PromptResponses;
import airhacks.zmcp.prompts.entity.PromptsMethods;
import airhacks.zmcp.router.control.RequestHandler;
import airhacks.zmcp.router.entity.Capability;
import airhacks.zmcp.router.entity.MCPRequest;

public class PromptsSTDIOProtocol implements RequestHandler {

    MessageSender messageSender;
    PromptSource promptSource;

    public PromptsSTDIOProtocol(Path promptsDir) {
        this(new PromptLoader(promptsDir));
    }

    /// For applications that embed zmcp and supply their own prompts.
    public PromptsSTDIOProtocol(PromptSource promptSource) {
        this.messageSender = new MessageSender();
        this.promptSource = promptSource;
    }

    @Override
    public Optional<Capability> capability() {
        return Optional.of(Capability.of("prompts", true));
    }

    /**
     * https://modelcontextprotocol.io/specification/2025-03-26/server/prompts#protocol-messages
     */
    @Override
    public boolean handleRequest(MCPRequest request) {
        Log.info("Processing request: " + request);
        var method = request.method();
        var id = request.id();
        var json = request.json();

        try {

            var optionalProtocol = PromptsMethods.fromString(method);
            if (optionalProtocol.isEmpty()) {
                Log.info("PromptsSTDIOProtocol is not responsible for: " + method);
                return false;
            }
            var protocol = optionalProtocol.get();
            switch (protocol) {
                case PROMPTS_LIST -> handleListPrompts(id);
                case PROMPTS_GET -> handleGetPrompt(id, json);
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

    void handleListPrompts(Object id) {
        var prompts = promptSource.all();
        var response = PromptResponses.listPrompts(id, prompts);
        messageSender.send(response);
    }

    /*
     * https://modelcontextprotocol.io/specification/2025-03-26/server/prompts#
     * getting-a-prompt
     */
    void handleGetPrompt(Object id, JSONObject json) {
        var params = json.getJSONObject("params");
        var promptName = params.getString("name");
        var prompt = this.promptSource.get(promptName, arguments(params));
        if (prompt.isEmpty()) {
            Log.error("Prompt not found: " + promptName);
            messageSender.sendInvalidParams(id, "Prompt not found: " + promptName);
            return;
        }

        var response = PromptResponses.getPrompt(id, prompt.get());
        messageSender.send(response);
    }

    static Map<String, String> arguments(JSONObject params) {
        if (params.isNull("arguments")) {
            return Map.of();
        }
        var arguments = params.getJSONObject("arguments");
        return arguments.keySet().stream().collect(Collectors.toMap(name -> name, arguments::getString));
    }
}
