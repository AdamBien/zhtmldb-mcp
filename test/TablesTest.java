import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;
import airhacks.zears.Ears;

void main() {
    Ears.verify(ears -> {
        listTables(ears);
        defineTable(ears);
    });
}

/// R1: List the tables
void listTables(Ears ears) {
    ears.shall(R1_1, R1_1.statement(), this::returnsNameFieldsAndNumberOfRecords);
    ears.shall(R1_2, R1_2.statement(), this::ordersTablesByName);
    ears.shall(R1_3, R1_3.statement(), this::reportsAnEmptyDatastore);
}

void returnsNameFieldsAndNumberOfRecords() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "one")).json();
    agent.store("b", Map.of("title", "two")).json();
    var listed = agent.list().json().getJSONArray("tables").toList();
    var expected = List.of(Map.of("table", "todos", "fields", List.of("title", "status", "log"), "records", 2));
    assert listed.equals(expected) : "expected %s but got %s".formatted(expected, listed);
}

void ordersTablesByName() throws IOException {
    var agent = Agent.start();
    Stream.of("notes", "alpha", "todos", "books").forEach(table -> agent.define(table, "title").json());
    var names = agent.list().json().getJSONArray("tables").toList().stream().map(table -> ((Map<?, ?>) table).get("table")).toList();
    var expected = List.of("alpha", "books", "notes", "todos");
    assert names.equals(expected) : "expected %s but got %s".formatted(expected, names);
}

void reportsAnEmptyDatastore() throws IOException {
    var answer = Agent.start().list().json();
    assert answer.getString("message").contains("empty") : "expected an empty datastore but got " + answer;
    assert answer.getJSONArray("tables").isEmpty() : "expected no table but got " + answer;
}

/// R2: Define a table
void defineTable(Ears ears) {
    ears.shall(R2_1, R2_1.statement(), this::createsATable);
    ears.shall(R2_2, R2_2.statement(), this::addsFieldsAfterTheDeclaredOnes);
    ears.shall(R2_3, R2_3.statement(), this::keepsDeclaredFields);
    ears.shall(R2_4, R2_4.statement(), this::returnsNameAndAllFields);
    ears.shall(R2_5, R2_5.statement(), this::returnsTheOutcome);
    ears.shall(R2_6, R2_6.statement(), this::createsTheDatastore);
    ears.shall(R2_7 + " — no name", R2_7.statement(), () -> Agent.start().define("", "title").rejectedWith("no table"));
    ears.shall(R2_7 + " — no field", R2_7.statement(), () -> Agent.start().define("todos").rejectedWith("no field"));
    for (var name : List.of("my todos", "../todos", "todos.old", "aufgäben")) {
        ears.shall(R2_8 + " — table " + name, R2_8.statement(), () -> rejectsTable(name));
        ears.shall(R2_8 + " — field " + name, R2_8.statement(), () -> rejectsField(name));
    }
    ears.shall(R2_9 + " — table", R2_9.statement(), () -> rejectsTable("index"));
    ears.shall(R2_9 + " — field", R2_9.statement(), () -> rejectsField("index"));
    ears.shall(R2_10 + " — table", R2_10.statement(), () -> rejectsTable("-todos"));
    ears.shall(R2_10 + " — field", R2_10.statement(), () -> rejectsField("-title"));
}

void createsATable() throws IOException {
    var agent = Agent.start();
    agent.define("todos", "title", "status").json();
    var listed = agent.list().json().getJSONArray("tables").getJSONObject(0);
    assert "todos".equals(listed.getString("table")) : "expected todos but got " + listed;
    assert listed.getJSONArray("fields").toList().equals(List.of("title", "status")) : "expected title and status but got " + listed;
}

void addsFieldsAfterTheDeclaredOnes() throws IOException {
    var agent = Agent.withTodos();
    agent.define("todos", "due", "title", "area").json();
    var fields = agent.define("todos", "title").fields();
    var expected = List.of("title", "status", "log", "due", "area");
    assert fields.equals(expected) : "expected %s but got %s".formatted(expected, fields);
}

void keepsDeclaredFields() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "kept", "status", "open")).json();
    var fields = agent.define("todos", "log", "status").fields();
    var expected = List.of("title", "status", "log");
    assert fields.equals(expected) : "expected %s but got %s".formatted(expected, fields);
    assert agent.stored("a").equals(Map.of("title", "kept", "status", "open")) : "expected an unchanged record but got " + agent.stored("a");
}

void returnsNameAndAllFields() throws IOException {
    var answer = Agent.withTodos().define("todos", "due");
    assert "todos".equals(answer.json().getString("table")) : "expected todos but got " + answer;
    assert answer.fields().equals(List.of("title", "status", "log", "due")) : "expected all fields but got " + answer;
}

void returnsTheOutcome() throws IOException {
    var agent = Agent.start();
    var outcomes = List.of(
            agent.define("todos", "title").outcome(),
            agent.define("todos", "title", "status").outcome(),
            agent.define("todos", "status").outcome());
    var expected = List.of("created", "extended", "unchanged");
    assert outcomes.equals(expected) : "expected %s but got %s".formatted(expected, outcomes);
}

void createsTheDatastore() throws IOException {
    var agent = Agent.start();
    assert Files.notExists(agent.datastore()) : "expected no datastore yet: " + agent.datastore();
    agent.define("todos", "title").json();
    assert Files.isRegularFile(agent.datastore().resolve("todos").resolve("index.html")) : "expected the table in " + agent.datastore();
}

void rejectsTable(String name) throws IOException {
    var agent = Agent.start();
    agent.define(name, "title").rejectedWith("'%s'".formatted(name));
    assert Files.notExists(agent.datastore()) : "expected nothing to be created in " + agent.datastore();
}

void rejectsField(String name) throws IOException {
    var agent = Agent.start();
    agent.define("todos", "title", name).rejectedWith("'%s'".formatted(name));
    assert Files.notExists(agent.datastore()) : "expected nothing to be created in " + agent.datastore();
}
