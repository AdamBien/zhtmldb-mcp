import airhacks.zmcp.configuration.control.ZCfg;
import airhacks.zmcp.lifecycle.boundary.LifecycleSTDIOProtocol;
import airhacks.zmcp.prompts.boundary.PromptsSTDIOProtocol;
import airhacks.zmcp.resources.boundary.ResourcesSTDIOProtocol;
import airhacks.zmcp.router.boundary.FrontDoor;
import airhacks.zmcp.tools.boundary.ToolsSTDIOProtocol;
import org.json.JSONObject;

String INITIALIZE = """
        {"jsonrpc":"2.0","id":0,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"duke","version":"1"}}}""";
String PING = """
        {"jsonrpc":"2.0","id":99,"method":"ping"}""";
String LIST_RESOURCES = """
        {"jsonrpc":"2.0","id":1,"method":"resources/list"}""";

Path directory;
Path resources;

void main() throws IOException {
    ZCfg.load("zmcp-test");
    TestTools.register();
    this.directory = TemporaryFiles.directory();
    this.resources = TemporaryFiles.directory(this.directory.resolve("resources"));
    TemporaryFiles.file(this.resources.resolve("inside.txt"), "inside");
    var outside = TemporaryFiles.file(this.directory.resolve("outside.txt"), "outside");

    serverSurvivesInvalidMessage("{broken}");
    serverSurvivesInvalidMessage("not json");
    serverSurvivesInvalidMessage("""
            {"jsonrpc":"2.0","id":1,"method":"initialize"}""");
    unparsableMessageIsAnsweredWithNullId();
    pingIsAnsweredWithEmptyResultBeforeInitialization();

    notificationIsNeverAnswered("notifications/initialized");
    notificationIsNeverAnswered("notifications/cancelled");
    notificationIsNeverAnswered("notifications/unknown");

    requestIdIsReturnedUnchanged("\"abc\"");
    requestIdIsReturnedUnchanged("7");
    requestIdIsReturnedUnchanged("9007199254740991");

    requestIsAnsweredOnce("prompts/list");
    requestIsAnsweredOnce("resources/list");
    requestIsAnsweredOnce("tools/list");

    unknownNameIsReported("tools/call", "{\"name\":\"unknown\",\"arguments\":{}}", -32602, "Tool not found: unknown");
    unknownNameIsReported("prompts/get", "{\"name\":\"unknown\"}", -32602, "Prompt not found: unknown");
    unknownNameIsReported("resources/read", "{\"uri\":\"file:///unknown.txt\"}", -32002, "Resource not found: file:///unknown.txt");
    unknownNameIsReported("unknown/method", "{}", -32601, "Method not found: unknown/method");

    missingParamsAreInvalid("tools/call");
    missingParamsAreInvalid("prompts/get");
    missingParamsAreInvalid("resources/read");

    toolArgumentsAreOptional();
    toolOutputIsReturnedUnchanged("");
    toolOutputIsReturnedUnchanged("Grüße");

    onlyInsideIsListed();
    listedResourceIsReadable();

    TemporaryFiles.link(this.resources.resolve("link.txt"), outside);
    onlyInsideIsListed();
    resourceOutsideOfRootIsNotFound(outside.toUri().toString());
    resourceOutsideOfRootIsNotFound(this.resources.toUri() + "../outside.txt");
    resourceOutsideOfRootIsNotFound(this.resources.toUri() + "link.txt");
    resourceOutsideOfRootIsNotFound("../outside.txt");
}

void serverSurvivesInvalidMessage(String invalid) throws IOException {
    var responses = exchange(invalid, INITIALIZE, PING);
    assert responses.size() == 3 : "expected 3 responses to %s but got %s".formatted(invalid, responses);
    assert responses.getFirst().has("error") : "expected an error but got " + responses.getFirst();
    assert responses.getLast().getInt("id") == 99 : "expected the ping response but got " + responses.getLast();
}

void unparsableMessageIsAnsweredWithNullId() throws IOException {
    var response = exchange("{broken}").getFirst();
    assert JSONObject.NULL.equals(response.opt("id")) && response.has("id") : "expected a null id but got " + response;
    assertErrorCode(response, -32700);
}

void pingIsAnsweredWithEmptyResultBeforeInitialization() throws IOException {
    var response = exchange(PING).getFirst();
    JSONAssertions.assertEquals(response, """
            {"jsonrpc":"2.0","id":99,"result":{}}""");
}

void notificationIsNeverAnswered(String method) throws IOException {
    var responses = exchange(INITIALIZE, """
            {"jsonrpc":"2.0","method":"%s"}""".formatted(method));
    assert responses.size() == 1 : "expected no response to %s but got %s".formatted(method, responses);
}

void requestIdIsReturnedUnchanged(String id) throws IOException {
    var response = exchange(INITIALIZE, """
            {"jsonrpc":"2.0","id":%s,"method":"tools/list"}""".formatted(id)).getLast();
    var returned = JSONObject.valueToString(response.get("id"));
    assert id.equals(returned) : "expected id %s but got %s".formatted(id, returned);
}

void requestIsAnsweredOnce(String method) throws IOException {
    var responses = exchange(INITIALIZE, """
            {"jsonrpc":"2.0","id":1,"method":"%s"}""".formatted(method));
    assert responses.size() == 2 : "expected one response to %s but got %s".formatted(method, responses);
    assert responses.getLast().has("result") : "expected a result but got " + responses.getLast();
}

void unknownNameIsReported(String method, String params, int code, String expected) throws IOException {
    var response = exchange(INITIALIZE, """
            {"jsonrpc":"2.0","id":1,"method":"%s","params":%s}""".formatted(method, params)).getLast();
    assertErrorCode(response, code);
    var message = response.getJSONObject("error").getString("message");
    assert expected.equals(message) : "expected '%s' but got '%s'".formatted(expected, message);
}

void missingParamsAreInvalid(String method) throws IOException {
    assertErrorCode(exchange(INITIALIZE, """
            {"jsonrpc":"2.0","id":1,"method":"%s"}""".formatted(method)).getLast(), -32602);
}

void toolArgumentsAreOptional() throws IOException {
    var response = exchange(INITIALIZE, """
            {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"error"}}""").getLast();
    assert response.getJSONObject("result").getBoolean("isError") : "expected a tool error but got " + response;
}

void toolOutputIsReturnedUnchanged(String text) throws IOException {
    var response = exchange(INITIALIZE, """
            {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"echo","arguments":{"input":"%s"}}}""".formatted(text)).getLast();
    var returned = response.getJSONObject("result").getJSONArray("content").getJSONObject(0).getString("text");
    assert text.equals(returned) : "expected '%s' but got '%s'".formatted(text, returned);
}

void onlyInsideIsListed() throws IOException {
    var listed = exchange(INITIALIZE, LIST_RESOURCES).getLast().getJSONObject("result").getJSONArray("resources");
    assert listed.length() == 1 : "expected one resource but got " + listed;
    var name = listed.getJSONObject(0).getString("name");
    assert "inside.txt".equals(name) : "expected inside.txt but got " + name;
}

void listedResourceIsReadable() throws IOException {
    var listed = exchange(INITIALIZE, LIST_RESOURCES).getLast().getJSONObject("result").getJSONArray("resources");
    var response = read(listed.getJSONObject(0).getString("uri"));
    var text = response.getJSONObject("result").getJSONArray("contents").getJSONObject(0).getString("text");
    assert "inside".equals(text) : "expected 'inside' but got '%s'".formatted(text);
}

void resourceOutsideOfRootIsNotFound(String uri) throws IOException {
    assertErrorCode(read(uri), -32002);
}

JSONObject read(String uri) throws IOException {
    return exchange(INITIALIZE, """
            {"jsonrpc":"2.0","id":1,"method":"resources/read","params":{"uri":"%s"}}""".formatted(uri)).getLast();
}

void assertErrorCode(JSONObject response, int expected) {
    assert response.has("error") : "expected error %d but got %s".formatted(expected, response);
    var code = response.getJSONObject("error").getInt("code");
    assert code == expected : "expected error %d but got %s".formatted(expected, response);
}

List<JSONObject> exchange(String... messages) throws IOException {
    var originalIn = System.in;
    var originalOut = System.out;
    var out = new ByteArrayOutputStream();
    System.setIn(new ByteArrayInputStream(String.join("\n", messages).getBytes(StandardCharsets.UTF_8)));
    System.setOut(new PrintStream(out, true, StandardCharsets.US_ASCII));
    try {
        var resources = new ResourcesSTDIOProtocol(this.resources);
        var tools = new ToolsSTDIOProtocol();
        var prompts = new PromptsSTDIOProtocol(this.directory);
        var lifecycle = new LifecycleSTDIOProtocol(List.of(resources, tools, prompts));
        new FrontDoor(List.of(resources, tools, prompts, lifecycle)).start();
    } finally {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }
    return out.toString(StandardCharsets.UTF_8)
            .lines()
            .map(JSONObject::new)
            .toList();
}
