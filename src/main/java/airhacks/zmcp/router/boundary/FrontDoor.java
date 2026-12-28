package airhacks.zmcp.router.boundary;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.control.MessageSender;
import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.router.control.RequestHandler;
import airhacks.zmcp.router.entity.MCPRequest;

public class FrontDoor {

    List<RequestHandler> requestHandlers;
    MessageSender messageSender;

    public FrontDoor(List<RequestHandler> requestHandlers) {
        this.requestHandlers = requestHandlers;
        this.messageSender = new MessageSender();
    }

    public void start() throws IOException {
        Log.info("Starting StdioTransport");
        try (var isr = new InputStreamReader(System.in); var reader = new BufferedReader(isr)) {
            while (true) {
                try {
                    Log.info("Waiting for next message...");
                    var line = reader.readLine();
                    if (line == null) {
                        Log.info("Connection closed by client ");
                        break;
                    }
                    if (line.isBlank()) {
                        Log.info("Received blank line, skipping");
                        continue;
                    }
                    Log.request(line);
                    dispatchRequest(line);
                } catch (IOException e) {
                    Log.error("Error reading from input: " + e);
                    break;
                }
            }
        } finally {
            Log.info("StdioTransport stopped");
        }
    }

    void dispatchRequest(String request) {
        if (request == null) {
            Log.error("Received null request");
            messageSender.sendInvalidJSONRPCRequestFormat(JSONObject.NULL);
            return;
        }

        JSONObject json;
        try {
            json = new JSONObject(request);
        } catch (IllegalArgumentException e) {
            Log.error("Invalid JSON-RPC request format: " + e.getMessage());
            messageSender.sendInvalidJSONRPCRequestFormat(JSONObject.NULL);
            return;
        }

        var method = json.optString("method", "");
        if (!json.has("id")) {
            Log.info("Received notification: " + method);
            return;
        }
        var id = json.get("id");
        Log.info("Processing method: " + method + ", id: " + id);

        var mcpRequest = new MCPRequest(id, method, json);
        var requestHandled = this.requestHandlers
                .stream()
                .map(requestHandler -> requestHandler.handleRequest(mcpRequest))
                .filter(Boolean::booleanValue)
                .findAny()
                .isPresent();
        if (!requestHandled) {
            Log.error("No request handler found for method: " + method);
            messageSender.sendError(id, -32601, "Method not found: " + method);
        }
    }

}
