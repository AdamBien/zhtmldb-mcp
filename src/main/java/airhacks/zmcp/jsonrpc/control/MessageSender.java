package airhacks.zmcp.jsonrpc.control;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.entity.ErrorResponses;
import airhacks.zmcp.log.control.Log;

public class MessageSender {
    PrintWriter writer;

    public MessageSender() {
        this.writer = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
    }

    public void sendError(Object id, int code, String message) {
        Log.info("Sending error response");
        this.send(ErrorResponses.error(id, code, message));
    }
    public void methodNotImplementedYet(Object id) {
        sendError(id, -32601, "Method not implemented yet");
    }



    public void send(JSONObject jsonMessage) {
        var message = jsonMessage.toString();
        Log.response(message);
        writer.println(message);
    }


    public void sendInvalidJSONRPCRequestFormat(Object id) {     
        sendError(id, -32700, "Invalid JSON-RPC request format");
    }

    public void sendInternalError(Object id, String message) {
        sendError(id, -32603, "Internal error: " + message);
    }

    public void sendInvalidParams(Object id, String message) {
        sendError(id, -32602, message);
    }

    /// https://modelcontextprotocol.io/specification/2025-06-18/server/resources#error-handling
    public void sendResourceNotFound(Object id, String uri) {
        sendError(id, -32002, "Resource not found: " + uri);
    }
}
