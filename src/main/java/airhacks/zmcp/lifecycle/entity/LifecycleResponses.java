package airhacks.zmcp.lifecycle.entity;

import airhacks.zmcp.jsonrpc.entity.JsonRPCResponses;
import airhacks.zmcp.router.entity.Capability;
import java.util.List;
import org.json.JSONObject;

public interface LifecycleResponses {

    /// https://modelcontextprotocol.io/specification/2025-03-26/basic/lifecycle#initialize
    static JSONObject initialize(Object id, String protocolVersion, String serverVersion, List<Capability> capabilities) {
        var serverInfo = new JSONObject();
        serverInfo.put("name", "zmcp");
        serverInfo.put("version", serverVersion);

        var result = new JSONObject();
        result.put("protocolVersion", protocolVersion);
        result.put("capabilities", capabilities(capabilities));
        result.put("serverInfo", serverInfo);

        var response = JsonRPCResponses.response(id);
        response.put("result", result);
        return response;
    }

    static JSONObject capabilities(List<Capability> capabilities) {
        var capabilitiesJson = new JSONObject();
        for (var capability : capabilities) {
            capabilitiesJson.put(capability.name(), new JSONObject().put("listChanged", capability.listChanged()));
        }
        return capabilitiesJson;
    }

    static JSONObject ping(Object id) {
        var response = JsonRPCResponses.response(id);
        response.put("result", new JSONObject());
        return response;
    }
}
