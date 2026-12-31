import module java.net.http;
import org.json.JSONObject;

/// Only stops a hanging test; a busy build server needs several seconds for the first answer.
Duration TIMEOUT = Duration.ofSeconds(30);
String DEFINE_TODOS = """
        {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"define-table","arguments":{"table":"todos","fields":["title"]}}}""";
String LIST_PROMPTS = """
        {"jsonrpc":"2.0","id":2,"method":"prompts/list"}""";

HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

/// Runs the packaged application on the host, as the data owner does.
void main() throws Exception {
    servesTheDatastoreOf("zhtmldb-mcp", "-http");
    servesTheDatastoreOf("notes", "-http", "notes");
    servesTheDatastoreOf("notes", "notes", "-http");
    refusesToStartWithoutDatastore();
}

void servesTheDatastoreOf(String name, String... arguments) throws Exception {
    var server = Server.create();
    var datastore = server.home().resolve("data");
    var port = freePort();
    var settings = TemporaryFiles.directory(server.home().resolve("." + name));
    TemporaryFiles.file(settings.resolve("app.properties"), """
            db.dir=%s
            http.port=%d
            """.formatted(datastore, port));
    var application = start(server, arguments);
    try (var output = application.inputReader()) {
        var started = output.readLine();
        assert started != null && started.contains(":%d/mcp".formatted(port)) : "expected the address but got " + started;

        var defined = result(port, DEFINE_TODOS);
        assert !defined.getBoolean("isError") : "expected the table to be defined but got " + defined;
        var logged = output.readLine();
        assert logged.contains("tools/call define-table") && !logged.contains("title") : "expected the request without its content but got " + logged;
        assert Files.exists(datastore.resolve("todos/index.html")) : "expected the table in " + datastore;

        var prompts = result(port, LIST_PROMPTS).getJSONArray("prompts").toList().stream()
                .map(prompt -> ((Map<?, ?>) prompt).get("name"))
                .toList();
        assert prompts.contains("todos-add") : "expected the prompts of the new table but got " + prompts;

        portInUseIsReported(server, port, arguments);
    } finally {
        application.destroy();
        application.waitFor();
        Agent.delete(datastore);
    }
}

void portInUseIsReported(Server server, int port, String... arguments) throws Exception {
    var exit = server.run("", arguments);
    assert exit.code() == 1 && exit.out().isEmpty() : "expected no start but got " + exit;
    assert exit.err().contains(String.valueOf(port)) && exit.err().contains("http.port") : "expected the port but got " + exit.err();
}

void refusesToStartWithoutDatastore() throws Exception {
    var exit = Server.create().run("", "-http");
    assert exit.code() == 1 && exit.out().isEmpty() : "expected no start but got " + exit;
    assert exit.err().contains("db.dir") : "expected the missing setting but got " + exit.err();
}

/// Server.run waits for the exit, but this application runs until it is stopped.
Process start(Server server, String... arguments) throws IOException {
    var jar = Path.of(System.getProperty("java.class.path").split(File.pathSeparator)[0]).toAbsolutePath();
    var command = Stream.concat(
            Stream.of(Server.JAVA.toString(), "-Duser.home=" + server.home(), "-jar", jar.toString()),
            Stream.of(arguments)).toList();
    return new ProcessBuilder(command)
            .directory(server.workingDirectory().toFile())
            .redirectErrorStream(true)
            .start();
}

int freePort() throws IOException {
    try (var socket = new ServerSocket(0)) {
        return socket.getLocalPort();
    }
}

JSONObject result(int port, String message) throws Exception {
    var request = HttpRequest.newBuilder(URI.create("http://localhost:%d/mcp".formatted(port)))
            .timeout(TIMEOUT)
            .POST(HttpRequest.BodyPublishers.ofString(message))
            .build();
    var response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
    assert response.statusCode() == 200 : "expected 200 but got %d %s".formatted(response.statusCode(), response.body());
    return new JSONObject(response.body()).getJSONObject("result");
}
