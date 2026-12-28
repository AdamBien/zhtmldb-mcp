import airhacks.zears.Ears;
import org.json.JSONObject;

/// Runs the packaged application, as an MCP client does.
void main() {
    Ears.verify(this::offeredPrompts);
}

/// The way of a person through the running application
void offeredPrompts(Ears ears) {
    ears.shall("R1.1 — announced and listed", this::announcesAndLists);
    ears.shall("R1.2 — as an optional argument", this::acceptsOneOptionalText);
    ears.shall("R3.3 — entered in a client", () -> returns("todos-add", "größer 😀", "\n\ngrößer 😀"));
    ears.shall("R3.6 — entered in a client", () -> returns("review", "nur offene", "Review.\n\nnur offene"));
    ears.shall("R3.10 — reported to a client", () -> reports("unknown", "unknown prompt 'unknown', offered prompts: review, "));
    ears.shall("R5.1 — reported to a client", this::reportsAnUnreadableDatastore);
    ears.shall("R5.2 — within one session", this::answersAfterARejection);
    ears.shall("S1 — a prompt linked from outside", this::offersNoPromptFromOutside);
}

String INITIALIZE = """
        {"jsonrpc":"2.0","id":0,"method":"initialize","params":{"protocolVersion":"2025-06-18","clientInfo":{"name":"duke","version":"1"}}}
        """;
String LIST = """
        {"jsonrpc":"2.0","id":1,"method":"prompts/list"}
        """;

String get(String name, Map<String, String> arguments) {
    var params = new JSONObject().put("name", name).put("arguments", arguments);
    return new JSONObject().put("jsonrpc", "2.0").put("id", 1).put("method", "prompts/get").put("params", params) + "\n";
}

Agent withReview() throws IOException {
    var agent = Agent.withTodos();
    agent.define("prompts", "description", "text").json();
    agent.store(Map.of("table", "prompts", "key", "review", "fields", Map.of("description", "Open todos", "text", "Review."))).json();
    return agent;
}

/// All answers, starting with the one to initialize.
List<JSONObject> answers(Agent agent, String requests) throws Exception {
    var exit = Server.create().run(List.of("-Ddb.dir=" + agent.datastore()), INITIALIZE + requests);
    assert exit.code() == 0 : "expected a regular end but got " + exit;
    return exit.out().lines().map(JSONObject::new).toList();
}

List<Object> listed(JSONObject answer) {
    return answer.getJSONObject("result").getJSONArray("prompts").toList();
}

String text(JSONObject answer) {
    assert answer.has("result") : "expected a prompt but got " + answer;
    return answer.getJSONObject("result").getJSONArray("messages").getJSONObject(0).getJSONObject("content").getString("text");
}

void announcesAndLists() throws Exception {
    var answers = answers(withReview(), LIST);
    var capabilities = answers.getFirst().getJSONObject("result").getJSONObject("capabilities");
    assert capabilities.has("prompts") && capabilities.has("tools") : "expected prompts and tools but got " + capabilities;
    var prompts = listed(answers.getLast()).stream().map(prompt -> (Map<?, ?>) prompt).toList();
    assert prompts.size() == 9 : "expected nine prompts but got " + prompts;
    assert "review".equals(prompts.getFirst().get("name")) : "expected review but got " + prompts.getFirst();
    assert "stored: Open todos".equals(prompts.getFirst().get("description")) : "expected the description but got " + prompts.getFirst();
}

void acceptsOneOptionalText() throws Exception {
    for (var prompt : listed(answers(withReview(), LIST).getLast())) {
        var arguments = (List<?>) ((Map<?, ?>) prompt).get("arguments");
        assert arguments.size() == 1 : "expected one argument but got " + prompt;
        var argument = (Map<?, ?>) arguments.getFirst();
        assert "text".equals(argument.get("name")) && Boolean.FALSE.equals(argument.get("required")) : "expected an optional text but got " + argument;
    }
}

void returns(String name, String text, String expectedEnd) throws Exception {
    var request = text(answers(withReview(), get(name, Map.of("text", text))).getLast());
    assert request.endsWith(expectedEnd) : "expected '%s' at the end of '%s'".formatted(expectedEnd, request);
}

void reports(String name, String expected) throws Exception {
    var answer = answers(withReview(), get(name, Map.of())).getLast();
    assert answer.has("error") : "expected an error but got " + answer;
    var message = answer.getJSONObject("error").getString("message");
    assert message.contains(expected) : "expected '%s' but got '%s'".formatted(expected, message);
}

void reportsAnUnreadableDatastore() throws Exception {
    var agent = Agent.start();
    Files.writeString(agent.datastore(), "a file instead of a folder");
    var answers = answers(agent, LIST + get("todos-add", Map.of()));
    assert answers.size() == 3 : "expected three answers but got " + answers;
    for (var answer : answers.subList(1, 3)) {
        assert answer.toString().contains("the datastore cannot be read: NotDirectoryException") : "expected the reason but got " + answer;
    }
}

void answersAfterARejection() throws Exception {
    var answers = answers(withReview(), get("unknown", Map.of()) + get("review", Map.of()));
    assert answers.get(1).has("error") : "expected a rejection but got " + answers.get(1);
    assert "Review.".equals(text(answers.get(2))) : "expected the stored text but got " + answers.get(2);
}

void offersNoPromptFromOutside() throws Exception {
    var outside = Agent.start();
    outside.define("prompts", "text").json();
    outside.store(Map.of("table", "prompts", "key", "secret", "fields", Map.of("text", "classified"))).json();
    var linkedTable = Agent.withTodos();
    Files.createSymbolicLink(linkedTable.datastore().resolve("prompts"), outside.datastore().resolve("prompts"));
    var linkedRecord = withReview();
    Files.createSymbolicLink(linkedRecord.page("prompts", "secret"), outside.page("prompts", "secret"));
    for (var agent : List.of(linkedTable, linkedRecord)) {
        var answers = answers(agent, LIST + get("secret", Map.of()));
        assert answers.get(2).has("error") : "expected a rejection but got " + answers.get(2);
        assert answers.stream().noneMatch(answer -> answer.toString().contains("classified")) : "content from outside: " + answers;
    }
}
