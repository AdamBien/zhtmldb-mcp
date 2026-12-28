import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;
import airhacks.zears.Ears;

void main() {
    Ears.verify(this::findRecords);
}

/// R4: Find records
void findRecords(Ears ears) {
    ears.shall(R4_1, R4_1.statement(), () -> finds(Map.of("table", "todos", "terms", List.of("milk", "open")), "todos/a"));
    ears.shall(R4_2, R4_2.statement(), () -> finds(Map.of("terms", List.of("milk")), "notes/m", "todos/a", "todos/b"));
    ears.shall(R4_3, R4_3.statement(), () -> finds(Map.of("table", "todos"), "todos/a", "todos/b", "todos/milestone"));
    ears.shall(R4_4 + " — in the key", R4_4.statement(), () -> finds(Map.of("table", "todos", "terms", List.of("milestone")), "todos/milestone"));
    ears.shall(R4_4 + " — in every value", R4_4.statement(), () -> finds(Map.of("table", "todos", "terms", List.of("done")), "todos/b", "todos/milestone"));
    ears.shall(R4_5, R4_5.statement(), () -> finds(Map.of("table", "todos", "fields", Map.of("status", "done")), "todos/b"));
    ears.shall(R4_6, R4_6.statement(), () -> finds(Map.of("table", "todos", "fields", Map.of("status", "")), "todos/a", "todos/b"));
    ears.shall(R4_7, R4_7.statement(), () -> finds(Map.of("table", "todos", "terms", List.of("UY MI")), "todos/a"));
    ears.shall(R4_8, R4_8.statement(), this::returnsTableKeyAndAllFields);
    ears.shall(R4_9, R4_9.statement(), this::ordersByTableThenKey);
    ears.shall(R4_10, R4_10.statement(), this::cutsLongValues);
    ears.shall(R4_11, R4_11.statement(), this::reportsNoMatch);
    ears.shall(R4_12, R4_12.statement(), this::returnsTheReadableRecords);
    ears.shall(R4_13, R4_13.statement(), this::namesTheUnreadableRecord);
    ears.shall(R4_14, R4_14.statement(), () -> shopping().find(Map.of()).rejectedWith("neither a table nor a term"));
    ears.shall(R4_15, R4_15.statement(), () -> shopping().find(Map.of("table", "tasks")).rejectedWith("'tasks'", "notes, todos"));
    ears.shall(R4_16, R4_16.statement(),
            () -> shopping().find(Map.of("table", "todos", "fields", Map.of("state", "x"))).rejectedWith("state", "title, status, log"));
    ears.shall(R4_17 + " — unknown in all tables", R4_17.statement(),
            () -> shopping().find(Map.of("fields", Map.of("state", "x"))).rejectedWith("state"));
    ears.shall(R4_17 + " — known in one table", R4_17.statement(), () -> finds(Map.of("fields", Map.of("status", "open")), "todos/a"));
    ears.shall(R4_18 + " — declared only", R4_18.statement(), () -> finds(Map.of("table", "todos", "fields", Map.of("log", "x"))));
    ears.shall(R4_18 + " — stored only", R4_18.statement(), this::findsStoredFields);
}

/// Table notes: m; table todos: a, b, milestone.
Agent shopping() throws IOException {
    var agent = Agent.withTodos();
    agent.define("notes", "title").json();
    agent.store("a", Map.of("title", "Buy Milk", "status", "open")).json();
    agent.store("b", Map.of("title", "milk the cow", "status", "done")).json();
    agent.store("milestone", Map.of("title", "well done")).json();
    agent.store(Map.of("table", "notes", "key", "m", "fields", Map.of("title", "MILK prices"))).json();
    return agent;
}

void finds(Map<String, Object> search, String... expected) throws IOException {
    var matches = shopping().find(search).matches();
    assert matches.equals(List.of(expected)) : "expected %s but got %s".formatted(List.of(expected), matches);
}

void returnsTableKeyAndAllFields() throws IOException {
    var agent = shopping();
    agent.storeUndeclared("todos", "a", "owner", "duke");
    var match = agent.find(Map.of("table", "todos", "terms", List.of("buy"))).json().getJSONArray("records").getJSONObject(0).toMap();
    var expected = Map.of("table", "todos", "key", "a", "fields", Map.of("title", "Buy Milk", "status", "open", "owner", "duke"));
    assert match.equals(expected) : "expected %s but got %s".formatted(expected, match);
}

void ordersByTableThenKey() throws IOException {
    var agent = Agent.withTodos();
    agent.define("notes", "title").json();
    for (var key : List.of("c", "a", "b")) {
        agent.store(key, Map.of("title", "x")).json();
        agent.store(Map.of("table", "notes", "key", key, "fields", Map.of("title", "x"))).json();
    }
    var matches = agent.find(Map.of("terms", List.of("x"))).matches();
    var expected = List.of("notes/a", "notes/b", "notes/c", "todos/a", "todos/b", "todos/c");
    assert matches.equals(expected) : "expected %s but got %s".formatted(expected, matches);
}

void cutsLongValues() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "x".repeat(200), "log", "😀".repeat(201))).json();
    var match = agent.find(Map.of("table", "todos")).json().getJSONArray("records").getJSONObject(0);
    var fields = match.getJSONObject("fields");
    assert "x".repeat(200).equals(fields.getString("title")) : "expected 200 characters in full but got " + fields.getString("title").length();
    assert "😀".repeat(200).equals(fields.getString("log")) : "expected the first 200 characters but got " + fields.getString("log");
    assert match.getJSONArray("cut").toList().equals(List.of("log")) : "expected only log to be marked but got " + match.getJSONArray("cut");
}

void reportsNoMatch() throws IOException {
    var answer = shopping().find(Map.of("terms", List.of("bread"))).json();
    assert "no record was found".equals(answer.getString("message")) : "expected a report but got " + answer;
    assert answer.getJSONArray("records").isEmpty() : "expected no record but got " + answer;
}

void returnsTheReadableRecords() throws IOException {
    var agent = shopping();
    agent.breakRecord("todos", "a");
    var matches = agent.find(Map.of("terms", List.of("milk"))).matches();
    assert matches.equals(List.of("notes/m", "todos/b")) : "expected the readable records but got " + matches;
}

void namesTheUnreadableRecord() throws IOException {
    var agent = shopping();
    agent.breakRecord("todos", "a");
    var unreadable = agent.find(Map.of("table", "todos", "terms", List.of("bread"))).unreadable();
    assert unreadable.equals(List.of("todos/a")) : "expected todos/a but got " + unreadable;
}

void findsStoredFields() throws IOException {
    var agent = shopping();
    agent.storeUndeclared("todos", "a", "owner", "duke");
    var matches = agent.find(Map.of("table", "todos", "fields", Map.of("owner", "duke"))).matches();
    assert matches.equals(List.of("todos/a")) : "expected todos/a but got " + matches;
}
