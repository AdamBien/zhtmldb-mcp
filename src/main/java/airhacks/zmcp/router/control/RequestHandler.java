package airhacks.zmcp.router.control;

import java.util.Optional;

import org.json.JSONObject;

import airhacks.zmcp.router.entity.Capability;
import airhacks.zmcp.router.entity.MCPRequest;

public interface RequestHandler {

    /// The response to the request, or empty if the handler is not responsible for its method.
    Optional<JSONObject> handleRequest(MCPRequest request);

    default Optional<Capability> capability(){
        return Optional.empty();
    }
}
