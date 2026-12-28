package airhacks.zmcp.router.entity;

import org.json.JSONObject;

    public record MCPRequest(Object id, String method, JSONObject json) {

}
