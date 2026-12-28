import static airhacks.zhtmldbmcp.prompts.Requirement.Rn.*;
import airhacks.zears.Ears;
import airhacks.zhtmldbmcp.prompts.boundary.Prompts;
import airhacks.zhtmldbmcp.records.boundary.FindRecords;
import airhacks.zhtmldbmcp.records.boundary.ReadRecord;
import airhacks.zhtmldbmcp.records.boundary.StoreRecord;

List<String> DERIVED = List.of("todos-add", "todos-find", "todos-summarize", "todos-update");
List<String> USING_THE_CONVERSATION = List.of("todos-add", "todos-find", "todos-update");

void main() {
    Ears.verify(ears -> {
        pickAPrompt(ears);
        tellTheAgentWhatToDo(ears);
        answerFailedRequests(ears);
    });
}

/// R3: Pick a prompt
void pickAPrompt(Ears ears) {
    for (var name : DERIVED) {
        ears.shall(R3_1 + " — " + name, R3_1.statement(), () -> tells(name, "", "`todos`"));
        ears.shall(R3_2 + " — " + name, R3_2.statement(), () -> tells(name, "", "title, status, log"));
        ears.shall(R3_3 + " — " + name, R3_3.statement(), () -> tells(name, "100 % größer\nals %s", "\n\n100 % größer\nals %s"));
        ears.shall(R3_4 + " — " + name, R3_4.statement(), () -> containsNoRecord(name));
        ears.shall(R3_7 + " — " + name, R3_7.statement(), () -> ignoresAnEmptyText(name));
    }
    ears.shall(R3_2 + " — none declared", R3_2.statement(), this::namesMissingFields);
    ears.shall(R3_5, R3_5.statement(), () -> returnsStored("Line 1\n\n  Line 2 & <more>", "", "Line 1\n\n  Line 2 & <more>"));
    ears.shall(R3_6, R3_6.statement(), () -> returnsStored("Review.", "Only open ones", "Review.\n\nOnly open ones"));
    ears.shall(R3_7 + " — stored", R3_7.statement(), () -> returnsStored("Review.", " ", "Review."));
    ears.shall(R3_8 + " — derived", R3_8.statement(), this::namesNewFields);
    ears.shall(R3_8 + " — stored", R3_8.statement(), this::returnsTheChangedText);
    ears.shall(R3_9, R3_9.statement(), this::changesNothing);
    ears.shall(R3_10, R3_10.statement(), this::namesTheOfferedPrompts);
    ears.shall(R3_10 + " — none offered", R3_10.statement(), this::namesNoPrompt);
    ears.shall(R3_11, R3_11.statement(), this::rejectsAMissingName);
    ears.shall(R3_12, R3_12.statement(), this::explainsABrokenTable);
    ears.shall(R3_13 + " — unreadable", R3_13.statement(), this::explainsAnUnreadablePrompt);
    ears.shall(R3_13 + " — no text", R3_13.statement(), () -> explains("review", Map.of("description", "Review"), "'text'"));
    ears.shall(R3_13 + " — reserved", R3_13.statement(), this::explainsAReservedName);
    ears.shall(R3_13 + " — broken table", R3_13.statement(), this::explainsABrokenTableOfPrompts);
    ears.shall(R3_14, R3_14.statement(), this::prefersTheDerivedPrompt);
}

/// Picks from the datastore chosen last.
String request(String name, String text) {
    return Prompts.pickPrompt(name, text).request();
}

/// The request contains all expected parts.
void tells(String name, String text, String... expected) throws IOException {
    Agent.withTodos();
    var request = request(name, text);
    var missing = Stream.of(expected).filter(part -> !request.contains(part)).toList();
    assert missing.isEmpty() : "expected %s in: %s".formatted(missing, request);
}

void omits(String name, String text, String... unexpected) throws IOException {
    Agent.withTodos();
    var request = request(name, text);
    var found = Stream.of(unexpected).filter(request::contains).toList();
    assert found.isEmpty() : "expected no %s in: %s".formatted(found, request);
}

Agent withPrompt(String name, Map<String, String> fields) throws IOException {
    var agent = Agent.withTodos();
    agent.define("prompts", "description", "text").json();
    agent.store(Map.of("table", "prompts", "key", name, "fields", fields)).json();
    return agent;
}

void rejected(String name, String... named) {
    var reason = Ears.rejects(IllegalArgumentException.class, () -> request(name, "")).getMessage();
    var missing = Stream.of(named).filter(part -> !reason.contains(part)).toList();
    assert missing.isEmpty() : "expected %s to be named in: %s".formatted(missing, reason);
}

void containsNoRecord(String name) throws IOException {
    Agent.withTodos().store("secret-key", Map.of("title", "classified")).json();
    var request = request(name, "");
    assert !request.contains("classified") && !request.contains("secret-key") : "expected no record in: " + request;
}

void ignoresAnEmptyText(String name) throws IOException {
    Agent.withTodos();
    var expected = request(name, "");
    assert expected.equals(request(name, " \n")) : "expected '%s' but got '%s'".formatted(expected, request(name, " \n"));
}

void namesMissingFields() throws IOException {
    var agent = Agent.withTodos();
    var index = agent.page("todos", "index");
    Files.writeString(index, Files.readString(index).replaceAll("<p>columns: .*</p>", ""));
    assert request("todos-find", "").contains("no declared fields") : "expected no fields in: " + request("todos-find", "");
}

void returnsStored(String stored, String entered, String expected) throws IOException {
    withPrompt("review", Map.of("description", "Review", "text", stored));
    var request = request("review", entered);
    assert expected.equals(request) : "expected '%s' but got '%s'".formatted(expected, request);
}

void namesNewFields() throws IOException {
    var agent = Agent.withTodos();
    assert !request("todos-add", "").contains("owner") : "expected no owner yet";
    agent.define("todos", "owner").json();
    assert request("todos-add", "").contains("title, status, log, owner") : "expected owner in: " + request("todos-add", "");
}

void returnsTheChangedText() throws IOException {
    var agent = withPrompt("review", Map.of("text", "Old."));
    assert "Old.".equals(request("review", "")) : "expected the old text but got " + request("review", "");
    agent.store(Map.of("table", "prompts", "key", "review", "fields", Map.of("text", "New."))).json();
    assert "New.".equals(request("review", "")) : "expected the new text but got " + request("review", "");
}

void changesNothing() throws IOException {
    var agent = withPrompt("review", Map.of("text", "Review."));
    var before = content(agent.datastore());
    Prompts.listPrompts().forEach(prompt -> request(prompt.name(), "text"));
    rejected("unknown", "unknown");
    assert before.equals(content(agent.datastore())) : "expected an unchanged datastore";
    var missing = Agent.start().datastore();
    Prompts.listPrompts();
    assert Files.notExists(missing) : "expected no datastore to be created";
}

/// Modification time and content by file.
Map<Path, String> content(Path datastore) throws IOException {
    var content = new TreeMap<Path, String>();
    try (var paths = Files.walk(datastore)) {
        for (var path : paths.toList()) {
            var text = Files.isRegularFile(path) ? Files.readString(path) : "";
            content.put(path, Files.getLastModifiedTime(path) + text);
        }
    }
    return content;
}

void namesTheOfferedPrompts() throws IOException {
    withPrompt("review", Map.of("text", "Review."));
    rejected("todo-add", "'todo-add'", "review, prompts-add", "todos-add, todos-find, todos-summarize, todos-update");
}

void namesNoPrompt() throws IOException {
    Agent.start();
    rejected("todos-add", "'todos-add'", "offered prompts: none");
}

void rejectsAMissingName() throws IOException {
    Agent.withTodos();
    rejected("", "no prompt given", "todos-add");
}

void explainsABrokenTable() throws IOException {
    Agent.withTodos().breakTable("todos");
    for (var name : DERIVED) {
        rejected(name, "'%s'".formatted(name), "declared fields of the table 'todos' are unreadable", "index.html");
    }
}

void explainsAnUnreadablePrompt() throws IOException {
    withPrompt("review", Map.of("text", "Review.")).breakRecord("prompts", "review");
    rejected("review", "'review'", "unreadable");
}

void explains(String name, Map<String, String> fields, String reason) throws IOException {
    withPrompt(name, fields);
    rejected(name, "'%s'".formatted(name), reason);
}

void explainsAReservedName() throws IOException {
    var agent = withPrompt("todos-add", Map.of("text", "Taken over."));
    var index = agent.page("todos", "index");
    Files.writeString(index, Files.readString(index).replaceAll("<p>columns: .*</p>", ""));
    rejected("todos-add", "stored prompt 'todos-add'", "reserved for the table 'todos'");
}

void explainsABrokenTableOfPrompts() throws IOException {
    withPrompt("review", Map.of("text", "Review.")).breakTable("prompts");
    rejected("review", "'review'", "declared fields of the table 'prompts' are unreadable");
}

void prefersTheDerivedPrompt() throws IOException {
    withPrompt("todos-add", Map.of("text", "Taken over."));
    var request = request("todos-add", "");
    assert request.contains("`todos`") && !request.contains("Taken over") : "expected the derived prompt but got " + request;
}

/// R4: Tell the agent what to do
void tellTheAgentWhatToDo(Ears ears) {
    var store = StoreRecord.TOOL_SPEC.get("name");
    var find = FindRecords.TOOL_SPEC.get("name");
    var read = ReadRecord.TOOL_SPEC.get("name");
    ears.shall(R4_1, R4_1.statement(), () -> tells("todos-add", "", "Store a new record in the table `todos`", store));
    ears.shall(R4_2, R4_2.statement(), () -> tells("todos-add", "", "Do not search for a similar record first"));
    ears.shall(R4_3, R4_3.statement(), () -> tells("todos-find", "", "Search the table `todos`", find, "answer me"));
    ears.shall(R4_4, R4_4.statement(), () -> tells("todos-summarize", "", "Read the records of the table `todos`", find, read, "summarize them"));
    ears.shall(R4_5, R4_5.statement(), () -> tells("todos-summarize", "only open ones", "focus of the summary:\n\nonly open ones"));
    ears.shall(R4_5 + " — not the whole table", R4_5.statement(), () -> omits("todos-summarize", "only open ones", "whole table"));
    ears.shall(R4_6, R4_6.statement(), () -> tells("todos-summarize", "", "Cover the whole table"));
    ears.shall(R4_7, R4_7.statement(), () -> tells("todos-update", "", "Find the record I mean", find, "change it", store));
    ears.shall(R4_8, R4_8.statement(), () -> tells("todos-update", "", "If several records fit, show them to me and ask which one I mean"));
    ears.shall(R4_9, R4_9.statement(), () -> tells("todos-update", "", "If no record fits, tell me and ask me"));
    ears.shall(R4_10, R4_10.statement(), () -> tells("todos-update", "", "Do not add a record"));
    for (var name : USING_THE_CONVERSATION) {
        ears.shall(R4_11 + " — " + name, R4_11.statement(), () -> tells(name, "", "Use our conversation"));
        ears.shall(R4_11 + " — " + name + " with a text", R4_11.statement(), () -> omits(name, "buy milk", "our conversation"));
        ears.shall(R4_12 + " — " + name, R4_12.statement(), () -> tells(name, "", "ask me about missing information"));
    }
}

/// R5: Answer failed requests
void answerFailedRequests(Ears ears) {
    ears.shall(R5_1 + " — list", R5_1.statement(), () -> reportsWhyItCannotBeRead(Prompts::listPrompts));
    ears.shall(R5_1 + " — pick", R5_1.statement(), () -> reportsWhyItCannotBeRead(() -> request("todos-add", "")));
    ears.shall(R5_2, R5_2.statement(), this::answersAfterAFailure);
}

void reportsWhyItCannotBeRead(Ears.Check request) throws IOException {
    var datastore = Agent.start().datastore();
    Files.writeString(datastore, "a file instead of a folder");
    var reason = Ears.rejects(UncheckedIOException.class, request).getMessage();
    assert reason.contains("cannot be read") && reason.contains("NotDirectory") : "expected the reason but got " + reason;
}

void answersAfterAFailure() throws IOException {
    var agent = Agent.start();
    Files.writeString(agent.datastore(), "a file instead of a folder");
    Ears.rejects(UncheckedIOException.class, Prompts::listPrompts);
    Files.delete(agent.datastore());
    agent.define("todos", "title").json();
    assert Prompts.listPrompts().size() == 4 : "expected four prompts but got " + Prompts.listPrompts();
}
