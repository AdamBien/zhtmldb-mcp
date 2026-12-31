import module java.net.http;
import airhacks.zmcp.configuration.control.ZCfg;
import airhacks.zmcp.lifecycle.boundary.LifecycleSTDIOProtocol;
import airhacks.zmcp.router.boundary.HttpFrontDoor;
import airhacks.zmcp.router.control.RequestHandler;
import airhacks.zmcp.router.entity.MCPRequest;
import airhacks.zmcp.tools.boundary.ToolsSTDIOProtocol;
import org.json.JSONObject;

/// The server thread does not inherit the class loader the test tools are registered with.
record RegisteredTools(RequestHandler tools, ClassLoader registered) implements RequestHandler {

    @Override
    public Optional<JSONObject> handleRequest(MCPRequest request) {
        Thread.currentThread().setContextClassLoader(this.registered);
        return this.tools.handleRequest(request);
    }
}

/// Only stops a hanging test; a busy build server needs several seconds for the first answer.
Duration TIMEOUT = Duration.ofSeconds(30);
String INITIALIZE = """
        {"jsonrpc":"2.0","id":0,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"duke","version":"1"}}}""";
String ECHO = """
        {"jsonrpc":"2.0","id":%d,"method":"tools/call","params":{"name":"echo","arguments":{"input":"%s"}}}""";

HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
URI endpoint;

void main() throws Exception {
    ZCfg.load("zmcp-test");
    TestTools.register();
    var tools = new RegisteredTools(new ToolsSTDIOProtocol(), Thread.currentThread().getContextClassLoader());
    var server = new HttpFrontDoor(List.of(tools, new LifecycleSTDIOProtocol(List.of(tools))), 0).start();
    this.endpoint = URI.create("http://localhost:%d/mcp".formatted(server.getAddress().getPort()));
    try {
        // comes first: a client initialized before the server was restarted does not initialize again
        toolsAreAvailableWithoutInitialization();
        initializeIsAnswered();
        notificationIsAcceptedWithoutBody();
        requestErrorIsReturnedAsResponse();
        invalidMessageIsRejected("{broken}");
        invalidMessageIsRejected("");
        invalidMessageIsRejected("[]");
        onlyPostIsAllowed("GET");
        onlyPostIsAllowed("DELETE");
        webPagesAreRejected();
        otherPathsAreNotFound();
        concurrentClientsReceiveTheirOwnResponse();
    } finally {
        server.stop(0);
    }
}

void toolsAreAvailableWithoutInitialization() throws Exception {
    var response = post(ECHO.formatted(1, "Grüße"));
    assertStatus(200, response);
    var type = response.headers().firstValue("Content-Type").orElse("none");
    assert "application/json".equals(type) : "expected application/json but got " + type;
    assert "Grüße".equals(echoed(response)) : "expected Grüße but got " + response.body();
}

void initializeIsAnswered() throws Exception {
    var response = post(INITIALIZE);
    assertStatus(200, response);
    var version = new JSONObject(response.body()).getJSONObject("result").getString("protocolVersion");
    assert "2025-06-18".equals(version) : "expected 2025-06-18 but got " + version;
}

void notificationIsAcceptedWithoutBody() throws Exception {
    var response = post("""
            {"jsonrpc":"2.0","method":"notifications/initialized"}""");
    assertStatus(202, response);
    assert response.body().isEmpty() : "expected no body but got " + response.body();
}

void requestErrorIsReturnedAsResponse() throws Exception {
    var response = post("""
            {"jsonrpc":"2.0","id":1,"method":"unknown/method"}""");
    assertStatus(200, response);
    assertErrorCode(-32601, response);
}

void invalidMessageIsRejected(String invalid) throws Exception {
    var response = post(invalid);
    assertStatus(400, response);
    assertErrorCode(-32700, response);
}

void onlyPostIsAllowed(String method) throws Exception {
    var response = send(request().method(method, HttpRequest.BodyPublishers.noBody()));
    assertStatus(405, response);
    var allowed = response.headers().firstValue("Allow").orElse("none");
    assert "POST".equals(allowed) : "expected POST but got " + allowed;
}

void webPagesAreRejected() throws Exception {
    var response = send(request()
            .header("Origin", "https://example.com")
            .POST(HttpRequest.BodyPublishers.ofString(ECHO.formatted(1, "hello"))));
    assertStatus(403, response);
    assert response.body().isEmpty() : "expected no body but got " + response.body();
}

void otherPathsAreNotFound() throws Exception {
    var other = HttpRequest.newBuilder(this.endpoint.resolve("/other")).timeout(TIMEOUT);
    assertStatus(404, send(other.POST(HttpRequest.BodyPublishers.ofString(INITIALIZE))));
}

void concurrentClientsReceiveTheirOwnResponse() throws Exception {
    try (var clients = Executors.newVirtualThreadPerTaskExecutor()) {
        var responses = new TreeMap<Integer, Future<HttpResponse<String>>>();
        for (var id = 0; id < 50; id++) {
            var request = ECHO.formatted(id, "client " + id);
            responses.put(id, clients.submit(() -> post(request)));
        }
        for (var response : responses.entrySet()) {
            var expected = "client " + response.getKey();
            var received = response.getValue().get();
            assert expected.equals(echoed(received)) : "expected '%s' but got %s".formatted(expected, received.body());
        }
    }
}

String echoed(HttpResponse<String> response) {
    return new JSONObject(response.body()).getJSONObject("result").getJSONArray("content").getJSONObject(0).getString("text");
}

void assertStatus(int expected, HttpResponse<String> response) {
    assert response.statusCode() == expected : "expected %d but got %d %s".formatted(expected, response.statusCode(), response.body());
}

void assertErrorCode(int expected, HttpResponse<String> response) {
    var code = new JSONObject(response.body()).getJSONObject("error").getInt("code");
    assert code == expected : "expected %d but got %s".formatted(expected, response.body());
}

HttpResponse<String> post(String message) throws Exception {
    return send(request().POST(HttpRequest.BodyPublishers.ofString(message)));
}

HttpRequest.Builder request() {
    return HttpRequest.newBuilder(this.endpoint)
            .timeout(TIMEOUT)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json, text/event-stream");
}

HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
    return this.client.send(request.build(), HttpResponse.BodyHandlers.ofString());
}
