package airhacks.zmcp.jsonrpc.entity;

import org.json.JSONObject;

public interface ErrorResponses {

    static String unsupportedProtocolVersion(int id, String message,String supported,String requested) {

        return """
                        {
                            "jsonrpc": "2.0",
                            "id": %d,
                            "error": {
                                "code":  -32602,
                                "message": "%s"
                            },
                             "data": {
                                "supported": ["%s"],
                                "requested": "%s"
                }
                        }"""
                .formatted(id, message,supported,requested);
    }

    /// The id is unknown if the message cannot be parsed.
    static JSONObject invalidJSONRPCRequestFormat() {
        return error(JSONObject.NULL, -32700, "Invalid JSON-RPC request format");
    }

    static JSONObject methodNotFound(Object id, String method) {
        return error(id, -32601, "Method not found: " + method);
    }

    static JSONObject methodNotImplementedYet(Object id) {
        return error(id, -32601, "Method not implemented yet");
    }

    static JSONObject invalidParams(Object id, String message) {
        return error(id, -32602, message);
    }

    static JSONObject internalError(Object id, String message) {
        return error(id, -32603, "Internal error: " + message);
    }

    /// https://modelcontextprotocol.io/specification/2025-06-18/server/resources#error-handling
    static JSONObject resourceNotFound(Object id, String uri) {
        return error(id, -32002, "Resource not found: " + uri);
    }

    static JSONObject error(Object id, int code, String message) {
        var jsonObject = new JSONObject();
        jsonObject.put("jsonrpc", "2.0");
        jsonObject.put("id", id);
        
        var errorObject = new JSONObject();
        errorObject.put("code", code);
        errorObject.put("message", message);
        jsonObject.put("error", errorObject);
        
        return jsonObject;
    }
}
