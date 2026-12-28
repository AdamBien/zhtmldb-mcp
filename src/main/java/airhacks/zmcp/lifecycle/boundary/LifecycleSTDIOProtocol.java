package airhacks.zmcp.lifecycle.boundary;

import java.util.List;
import java.util.Optional;

import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.control.MessageSender;
import airhacks.zmcp.lifecycle.entity.LifecycleMethods;
import airhacks.zmcp.lifecycle.entity.LifecycleResponses;
import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.router.control.RequestHandler;
import airhacks.zmcp.router.entity.Capability;
import airhacks.zmcp.router.entity.MCPRequest;
import airhacks.zmcp.version.control.Version;

public class LifecycleSTDIOProtocol implements RequestHandler {

    boolean isInitialized = false;

    MessageSender messageSender;

    List<Capability> capabilities;

    public LifecycleSTDIOProtocol(List<RequestHandler> announcedHandlers) {
        this.messageSender = new MessageSender();
        this.capabilities = announcedHandlers.stream()
                .map(RequestHandler::capability)
                .flatMap(Optional::stream)
                .toList();
    }

    public boolean handleRequest(MCPRequest request) {
        var method = request.method();
        var id = request.id();
        var json = request.json();

        if (!isInitialized && !isAllowedBeforeInitialization(method)) {
            Log.error("Server not initialized, rejecting method: " + method);
            messageSender.sendError(id, -32002, "Server not initialized");
            return true;
        }

        var lifecycleMethodOptional = LifecycleMethods.fromString(method);
        if (lifecycleMethodOptional.isEmpty()) {
            Log.info("LifecycleSTDIOProtocol is not responsible for method: " + method);
            return false;
        }
        var lifecycleMethod = lifecycleMethodOptional.get();
        switch (lifecycleMethod) {
            case INITIALIZE -> handleInitialize(id, json);
            case PING -> messageSender.send(LifecycleResponses.ping(id));
        }
        return true;
    }

    static boolean isAllowedBeforeInitialization(String method) {
        return LifecycleMethods.INITIALIZE.isMethod(method) || LifecycleMethods.PING.isMethod(method);
    }

    void handleInitialize(Object id, JSONObject json) {
        Log.info("Handling initialize request: " + json);
        try {
            var params = json.getJSONObject("params");
            var protocolVersion = params.getString("protocolVersion");
            var clientInfo = params.getJSONObject("clientInfo");
            var clientName = clientInfo.getString("name");
            var clientVersion = clientInfo.getString("version");

            Log.info("Initializing with protocol version: %s, client: %s %s".formatted(
                    protocolVersion, clientName, clientVersion));

            if (!"2025-03-26".equals(protocolVersion)) {
                Log.debug("Unsupported protocol version: " + protocolVersion);
            }

            var initializeResponse = LifecycleResponses.initialize(id, protocolVersion, Version.current(), this.capabilities);
            messageSender.send(initializeResponse);
            this.isInitialized = true;

        } catch (IllegalArgumentException e) {
            Log.error("Error parsing initialize request: " + e.getMessage());
            messageSender.sendInvalidParams(id, "Invalid params: " + e.getMessage());
        }
    }
}
