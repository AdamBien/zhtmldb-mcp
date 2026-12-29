package airhacks.zmcp.router.control;

import java.util.List;
import java.util.Optional;

import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.entity.ErrorResponses;
import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.router.entity.MCPRequest;

public record Dispatcher(List<RequestHandler> requestHandlers) {

    /// The response to the message, or empty if it is a notification.
    public Optional<JSONObject> dispatch(String message) {
        Log.request(message);
        var response = response(message);
        response.map(JSONObject::toString).ifPresent(Log::response);
        return response;
    }

    Optional<JSONObject> response(String message) {
        JSONObject json;
        try {
            json = new JSONObject(message);
        } catch (IllegalArgumentException e) {
            Log.error("Invalid JSON-RPC request format: " + e.getMessage());
            return Optional.of(ErrorResponses.invalidJSONRPCRequestFormat());
        }

        var method = json.optString("method", "");
        if (!json.has("id")) {
            Log.info("Received notification: " + method);
            return Optional.empty();
        }
        var id = json.get("id");
        Log.info("Processing method: " + method + ", id: " + id);
        return Optional.of(response(new MCPRequest(id, method, json)));
    }

    JSONObject response(MCPRequest request) {
        return this.requestHandlers.stream()
                .map(requestHandler -> requestHandler.handleRequest(request))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseGet(() -> methodNotFound(request));
    }

    static JSONObject methodNotFound(MCPRequest request) {
        Log.error("No request handler found for method: " + request.method());
        return ErrorResponses.methodNotFound(request.id(), request.method());
    }
}
