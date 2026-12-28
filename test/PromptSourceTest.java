import airhacks.zmcp.configuration.control.ZCfg;
import airhacks.zmcp.prompts.boundary.PromptsSTDIOProtocol;
import airhacks.zmcp.prompts.control.PromptSource;
import airhacks.zmcp.prompts.entity.Message;
import airhacks.zmcp.prompts.entity.PromptArgument;
import airhacks.zmcp.prompts.entity.PromptInstance;
import airhacks.zmcp.prompts.entity.PromptSignature;
import airhacks.zmcp.router.boundary.FrontDoor;
import org.json.JSONObject;

/// Greets with the arguments it receives.
record Greetings(List<String> names) implements PromptSource {

    @Override
    public List<PromptSignature> all() {
        return names.stream().map(Greetings::signature).toList();
    }

    @Override
    public Optional<PromptInstance> get(String name, Map<String, String> arguments) {
        if (name.equals("broken")) {
            throw new IllegalArgumentException("the greeting is broken");
        }
        if (name.equals("unavailable")) {
            throw new IllegalStateException("no greetings today");
        }
        return Optional.of(name)
                .filter(names::contains)
                .map(_ -> new PromptInstance(signature(name), "Greeting", Message.text("Hello " + new TreeMap<>(arguments))));
    }

    static PromptSignature signature(String name) {
        return new PromptSignature(name, "Greets", List.of(new PromptArgument("text", "Whom to greet", false)));
    }
}

void main() throws IOException {
    ZCfg.load("zmcp-test");
    listsTheCurrentPrompts();

    argumentsArePassedOn("""
            ,"arguments":{"text":"Grüße\\nDuke","mood":"happy"}""", "Hello {mood=happy, text=Grüße\nDuke}");
    argumentsArePassedOn("""
            ,"arguments":{}""", "Hello {}");
    argumentsArePassedOn("""
            ,"arguments":null""", "Hello {}");
    argumentsArePassedOn("", "Hello {}");

    requestFails("hello", """
            ,"arguments":"duke\"""", -32602, "arguments");
    requestFails("hello", """
            ,"arguments":{"text":42}""", -32602, "text");
    requestFails("unknown", "", -32602, "Prompt not found: unknown");
    requestFails("broken", "", -32602, "the greeting is broken");
    requestFails("unavailable", "", -32603, "no greetings today");
}

void listsTheCurrentPrompts() throws IOException {
    var names = new ArrayList<>(List.of("hello"));
    var protocol = new Greetings(names);
    assert listed(protocol).equals(List.of("hello")) : "expected hello but got " + listed(protocol);
    names.addFirst("welcome");
    assert listed(protocol).equals(List.of("welcome", "hello")) : "expected welcome and hello but got " + listed(protocol);
}

List<String> listed(PromptSource source) throws IOException {
    var prompts = exchange(source, """
            {"jsonrpc":"2.0","id":1,"method":"prompts/list"}""").getJSONObject("result").getJSONArray("prompts");
    return prompts.toList().stream().map(prompt -> ((Map<?, ?>) prompt).get("name").toString()).toList();
}

void argumentsArePassedOn(String arguments, String expected) throws IOException {
    var message = prompt("hello", arguments).getJSONObject("result").getJSONArray("messages").getJSONObject(0);
    var text = message.getJSONObject("content").getString("text");
    assert expected.equals(text) : "expected '%s' but got '%s'".formatted(expected, text);
}

void requestFails(String name, String arguments, int code, String reason) throws IOException {
    var response = prompt(name, arguments);
    assert response.has("error") : "expected an error but got " + response;
    var error = response.getJSONObject("error");
    assert error.getInt("code") == code : "expected %d but got %s".formatted(code, error);
    assert error.getString("message").contains(reason) : "expected '%s' but got %s".formatted(reason, error);
}

JSONObject prompt(String name, String arguments) throws IOException {
    return exchange(new Greetings(List.of("hello")), """
            {"jsonrpc":"2.0","id":1,"method":"prompts/get","params":{"name":"%s"%s}}""".formatted(name, arguments));
}

JSONObject exchange(PromptSource source, String request) throws IOException {
    var originalIn = System.in;
    var originalOut = System.out;
    var out = new ByteArrayOutputStream();
    System.setIn(new ByteArrayInputStream(request.getBytes(StandardCharsets.UTF_8)));
    System.setOut(new PrintStream(out, true, StandardCharsets.US_ASCII));
    try {
        new FrontDoor(List.of(new PromptsSTDIOProtocol(source))).start();
    } finally {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }
    return new JSONObject(out.toString(StandardCharsets.UTF_8));
}
