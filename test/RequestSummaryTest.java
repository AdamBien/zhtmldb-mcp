import airhacks.zmcp.router.control.RequestSummary;
import org.json.JSONObject;

String CALL = """
        {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"echo","arguments":{"input":"secret"}}}""";

void main() {
    summarizes(CALL, """
            {"result":{"isError":false,"content":[{"text":"secret"}]}}""", "tools/call echo 5 ms");
    summarizes(CALL, """
            {"result":{"isError":true,"content":[{"text":"secret"}]}}""", "tools/call echo 5 ms failed");
    summarizes(CALL, """
            {"error":{"code":-32602,"message":"secret"}}""", "tools/call echo 5 ms failed: -32602");
    summarizes("""
            {"id":1,"method":"resources/read","params":{"uri":"file:///duke.txt"}}""", "{\"result\":{}}", "resources/read file:///duke.txt 5 ms");
    summarizes("""
            {"id":1,"method":"tools/list"}""", "{\"result\":{}}", "tools/list 5 ms");
    summarizes("{secret}", """
            {"error":{"code":-32700}}""", "invalid message 5 ms failed: -32700");
    notificationHasNoResponse();
    clientsCannotControlTheTerminal();
    longNamesAreShortened();
}

void summarizes(String message, String response, String expected) {
    assertSummary(expected, message, Optional.of(new JSONObject(response)));
}

void notificationHasNoResponse() {
    assertSummary("notifications/initialized 5 ms", """
            {"method":"notifications/initialized"}""", Optional.empty());
}

void clientsCannotControlTheTerminal() {
    assertSummary("a?[2Jb?c?d 5 ms", """
            {"method":"a\\u001b[2Jb\\nc\\u009bd"}""", Optional.empty());
}

void longNamesAreShortened() {
    assertSummary("m".repeat(100) + "... 5 ms", """
            {"method":"%s"}""".formatted("m".repeat(5000)), Optional.empty());
}

void assertSummary(String expected, String message, Optional<JSONObject> response) {
    var summary = RequestSummary.of(message, response, Duration.ofMillis(5));
    assert expected.equals(summary) : "expected '%s' but got '%s'".formatted(expected, summary);
}
