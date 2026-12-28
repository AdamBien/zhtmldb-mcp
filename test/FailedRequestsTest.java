import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;
import airhacks.zears.Ears;

void main() {
    Ears.verify(this::failedRequests);
}

/// R6: Answer failed requests
void failedRequests(Ears ears) {
    ears.shall(R6_1 + " — define-table", R6_1.statement(),
            () -> Agent.start().define("my todos", "a b", "index").rejectedWith("'my todos'", "'a b'", "'index'"));
    ears.shall(R6_1 + " — store-record", R6_1.statement(), this::namesEveryInvalidPartOfARecord);
    ears.shall(R6_1 + " — find-records", R6_1.statement(),
            () -> Agent.withTodos().find(Map.of("table", "tasks", "fields", List.of("title"))).rejectedWith("'tasks'", "'fields'"));
    ears.shall(R6_1 + " — read-record", R6_1.statement(), () -> Agent.withTodos().read("tasks", "").rejectedWith("'tasks'", "no key"));
    ears.shall(R6_2 + " — not readable", R6_2.statement(), this::reportsWhyItCannotBeRead);
    ears.shall(R6_2 + " — not writable", R6_2.statement(), () -> unwritable().store("a", Map.of("title", "u")).rejectedWith(".zhtmldb.lock"));
    ears.shall(R6_3 + " — store-record", R6_3.statement(), this::storesNothing);
    ears.shall(R6_3 + " — define-table", R6_3.statement(), () -> unwritable().define("notes", "title").rejectedWith("nothing was stored"));
    ears.shall(R6_4, R6_4.statement(), this::answersAfterAFailure);
}

void namesEveryInvalidPartOfARecord() throws IOException {
    Agent.withTodos()
            .store(Map.of("table", "todos", "key", "a b", "fields", Map.of("state", "x", "title", "\u0007", "log", List.of("nested"))))
            .rejectedWith("'a b'", "state", "'title'", "'log'");
}

void reportsWhyItCannotBeRead() throws IOException {
    var agent = Agent.start();
    Files.writeString(agent.datastore(), "a file instead of a folder");
    agent.list().rejectedWith("cannot be read", "NotDirectory", agent.datastore().toString());
    agent.find(Map.of("terms", List.of("x"))).rejectedWith("cannot be read", "NotDirectory");
}

/// The lock cannot be opened. Missing permissions would not stop a test running as root.
Agent unwritable() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "t")).json();
    var lock = agent.datastore().resolve(".zhtmldb.lock");
    Files.delete(lock);
    Files.createDirectory(lock);
    return agent;
}

void storesNothing() throws IOException {
    var agent = unwritable();
    agent.store("a", Map.of("title", "u")).rejectedWith("nothing was stored");
    assert "t".equals(agent.stored("a").get("title")) : "expected the old title but got " + agent.stored("a");
}

void answersAfterAFailure() throws IOException {
    var agent = unwritable();
    agent.store("a", Map.of("title", "u")).rejectedWith("nothing was stored");
    Files.delete(agent.datastore().resolve(".zhtmldb.lock"));
    agent.store("a", Map.of("title", "u")).json();
    assert "u".equals(agent.stored("a").get("title")) : "expected the new title but got " + agent.stored("a");
}
