import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;
import airhacks.zears.Ears;
import airhacks.zhtmldbmcp.records.boundary.ReadRecord;

void main() {
    Ears.verify(this::readRecord);
}

/// R5: Read a record
void readRecord(Ears ears) {
    ears.shall(R5_1, R5_1.statement(), this::returnsAllFieldsInFull);
    for (var key : List.of("java", "Java-25", "../todos/java-25")) {
        ears.shall(R5_2 + " — " + key, R5_2.statement(), () -> rejects(key));
    }
    ears.shall(R5_3, R5_3.statement(), () -> Agent.withTodos().read("tasks", "a").rejectedWith("'tasks'", "todos"));
    ears.shall(R5_4 + " — no table", R5_4.statement(), () -> rejectsMissing(Map.of("key", "a"), "no table"));
    ears.shall(R5_4 + " — no key", R5_4.statement(), () -> rejectsMissing(Map.of("table", "todos"), "no key"));
    ears.shall(R5_5, R5_5.statement(), this::rejectsAnUnreadableRecord);
}

void returnsAllFieldsInFull() throws IOException {
    var agent = Agent.withTodos();
    var log = "a long line\n".repeat(500);
    agent.store("a", Map.of("title", "t", "log", log)).json();
    agent.storeUndeclared("todos", "a", "owner", "duke");
    var record = agent.read("todos", "a").json().toMap();
    var expected = Map.of("table", "todos", "key", "a", "fields", Map.of("title", "t", "log", log, "owner", "duke"));
    assert record.equals(expected) : "expected %s but got %s".formatted(expected, record);
}

void rejects(String key) throws IOException {
    var agent = Agent.withTodos();
    agent.store("java-25", Map.of("title", "t")).json();
    agent.read("todos", key).rejectedWith("'%s'".formatted(key), "find-records");
}

void rejectsMissing(Map<String, Object> request, String expected) throws IOException {
    Agent.withTodos();
    Agent.Answer.of(new ReadRecord().apply(request)).rejectedWith(expected);
}

void rejectsAnUnreadableRecord() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "t")).json();
    agent.breakRecord("todos", "a");
    agent.read("todos", "a").rejectedWith("todos", "'a'", "unreadable");
}
