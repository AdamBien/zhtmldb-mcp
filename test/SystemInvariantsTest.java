import airhacks.zears.Ears;
import org.json.JSONObject;

/// Runs the packaged application, as an MCP client does.
void main() {
    Ears.verify(this::systemInvariants);
}

/// Invariants of the system doc, and the way of an agent through the running application
void systemInvariants(Ears ears) {
    ears.shall("S1 — a table linked from outside", () -> insideOnly(this::linkTable));
    ears.shall("S1 — a record linked from outside", () -> insideOnly(this::linkRecord));
    ears.shall("S1 — an entity referring to a file outside", () -> insideOnly(this::referToFile));
    ears.shall("S2 — nothing configured", this::refusesToStart);
    ears.shall("S2 — an empty folder name", this::refusesAnEmptyChoice);
    ears.shall("S3 — a name", () -> usesTheDatastoreOf("notes", "notes"));
    ears.shall("S3 — the default name", () -> usesTheDatastoreOf("zhtmldb-mcp"));
    ears.shall("R1.1 — offered as tools", this::offersEveryOperation);
    ears.shall("R5.1 — after a restart", this::keepsRecordsAcrossSessions);
    ears.shall("R3.12 — two running applications", this::keepsChangesOfParallelApplications);
}

String INITIALIZE = """
        {"jsonrpc":"2.0","id":0,"method":"initialize","params":{"protocolVersion":"2025-06-18","clientInfo":{"name":"duke","version":"1"}}}
        """;

String call(String tool, Map<String, Object> arguments) {
    var params = new JSONObject().put("name", tool).put("arguments", arguments);
    return new JSONObject().put("jsonrpc", "2.0").put("id", 1).put("method", "tools/call").put("params", params) + "\n";
}

String define(String table) {
    return call("define-table", Map.of("table", table, "fields", List.of("title")));
}

String store(String table, String key, String title) {
    return call("store-record", Map.of("table", table, "key", key, "fields", Map.of("title", title)));
}

/// Texts returned by the tools, without the answer to initialize.
List<String> answers(Server.Exit exit) {
    assert exit.code() == 0 : "expected a clean exit but got " + exit;
    return exit.out().lines()
            .map(JSONObject::new)
            .skip(1)
            .map(response -> response.getJSONObject("result").getJSONArray("content").getJSONObject(0).getString("text"))
            .toList();
}

interface Escape {
    void prepare(Path datastore, Path outside) throws IOException;
}

void insideOnly(Escape escape) throws Exception {
    var server = Server.create();
    var outside = Agent.start();
    outside.define("private", "title").json();
    outside.store(Map.of("table", "private", "key", "secret", "fields", Map.of("title", "classified"))).json();
    var inside = Agent.withTodos();
    inside.store("a", Map.of("title", "public")).json();
    escape.prepare(inside.datastore(), outside.datastore());
    var chosen = List.of("-Ddb.dir=" + inside.datastore());
    var requests = INITIALIZE + call("list-tables", Map.of()) + call("find-records", Map.of("terms", List.of("c")))
            + call("read-record", Map.of("table", "private", "key", "secret"))
            + call("read-record", Map.of("table", "todos", "key", "secret"))
            + call("read-record", Map.of("table", "../" + outside.datastore().getFileName() + "/private", "key", "secret"));
    var answers = answers(server.run(chosen, requests));
    assert answers.size() == 5 : "expected five answers but got " + answers;
    assert answers.get(1).contains("public") : "expected the record inside but got " + answers.get(1);
    assert answers.stream().noneMatch(answer -> answer.contains("classified")) : "content from outside: " + answers;
    assert answers.stream().skip(2).noneMatch(answer -> answer.startsWith("{")) : "expected only rejections but got " + answers;
}

void linkTable(Path datastore, Path outside) throws IOException {
    Files.createSymbolicLink(datastore.resolve("private"), outside.resolve("private"));
}

void linkRecord(Path datastore, Path outside) throws IOException {
    Files.createSymbolicLink(datastore.resolve("todos/secret.html"), outside.resolve("private/secret.html"));
}

void referToFile(Path datastore, Path outside) throws IOException {
    var file = Files.writeString(outside.resolve("plain.txt"), "classified");
    var page = datastore.resolve("todos/secret.html");
    Files.writeString(page, """
            <!DOCTYPE html [<!ENTITY outside SYSTEM "%s">]>
            <html><body><dl><dt>title</dt><dd>&outside;</dd></dl></body></html>
            """.formatted(file.toUri()));
}

void refusesToStart() throws Exception {
    var server = Server.create();
    var exit = server.run(INITIALIZE, "notes");
    assert exit.code() != 0 && exit.out().isEmpty() : "expected no start but got " + exit;
    assert exit.err().contains("db.dir") && exit.err().contains("~/.notes/app.properties") : "expected the missing setting but got " + exit.err();
    try (var files = Files.list(server.workingDirectory())) {
        assert files.findAny().isEmpty() : "expected an untouched working directory";
    }
}

void refusesAnEmptyChoice() throws Exception {
    var exit = Server.create().run(List.of("-Ddb.dir= "), INITIALIZE);
    assert exit.code() != 0 && exit.out().isEmpty() : "expected no start but got " + exit;
}

void usesTheDatastoreOf(String name, String... arguments) throws Exception {
    var server = Server.create();
    for (var configured : List.of("zhtmldb-mcp", "zhtmldb", "notes")) {
        var settings = TemporaryFiles.directory(server.home().resolve("." + configured));
        TemporaryFiles.file(settings.resolve("app.properties"), "db.dir=" + server.home().resolve(configured + "-data"));
    }
    answers(server.run(INITIALIZE + define("talks"), arguments));
    try (var datastores = Files.list(server.home())) {
        var used = datastores.map(folder -> folder.getFileName().toString()).filter(folder -> folder.endsWith("-data")).toList();
        Agent.delete(server.home().resolve(name + "-data"));
        assert used.equals(List.of(name + "-data")) : "expected only %s-data but got %s".formatted(name, used);
    }
}

void offersEveryOperation() throws Exception {
    var agent = Agent.start();
    var list = """
            {"jsonrpc":"2.0","id":1,"method":"tools/list"}
            """;
    var exit = Server.create().run(List.of("-Ddb.dir=" + agent.datastore()), INITIALIZE + list);
    var tools = new JSONObject(exit.out().lines().toList().getLast()).getJSONObject("result").getJSONArray("tools").toList();
    var names = tools.stream().map(tool -> ((Map<?, ?>) tool).get("name")).toList();
    var expected = List.of("list-tables", "define-table", "store-record", "find-records", "read-record");
    assert names.equals(expected) : "expected %s but got %s".formatted(expected, names);
}

void keepsRecordsAcrossSessions() throws Exception {
    var chosen = List.of("-Ddb.dir=" + Agent.start().datastore());
    var server = Server.create();
    answers(server.run(chosen, INITIALIZE + define("todos") + store("todos", "a", "größer 😀")));
    var answer = answers(server.run(chosen, INITIALIZE + call("read-record", Map.of("table", "todos", "key", "a")))).getFirst();
    var title = new JSONObject(answer).getJSONObject("fields").getString("title");
    assert "größer 😀".equals(title) : "expected 'größer 😀' but got '%s'".formatted(title);
}

void keepsChangesOfParallelApplications() throws Exception {
    var agent = Agent.withTodos();
    var chosen = List.of("-Ddb.dir=" + agent.datastore());
    try (var applications = Executors.newFixedThreadPool(3)) {
        var running = Stream.of("x", "y", "z")
                .map(name -> applications.submit(() -> answers(Server.create().run(chosen, INITIALIZE + appends(name)))))
                .toList();
        for (var application : running) {
            application.get();
        }
    }
    var lines = agent.stored("shared").get("log").toString().lines().distinct().count();
    assert lines == 60 : "expected 60 lines but got " + lines;
}

String appends(String name) {
    return IntStream.range(0, 20)
            .mapToObj(number -> call("store-record", Map.of("table", "todos", "key", "shared", "append", Map.of("log", name + number))))
            .collect(Collectors.joining());
}
