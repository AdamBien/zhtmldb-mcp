import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;
import airhacks.zears.Ears;

void main() {
    Ears.verify(this::storeRecord);
}

/// R3: Store a record
void storeRecord(Ears ears) {
    ears.shall(R3_1, R3_1.statement(), this::generatesAKeyFromTheTime);
    ears.shall(R3_2, R3_2.statement(), this::createsARecordUnderTheKey);
    ears.shall(R3_3, R3_3.statement(), this::doesNotAbbreviateKeys);
    ears.shall(R3_4, R3_4.statement(), this::replacesGivenFields);
    ears.shall(R3_5, R3_5.statement(), this::keepsOtherFields);
    ears.shall(R3_6, R3_6.statement(), this::appendsOnANewLine);
    ears.shall(R3_7 + " — a missing field", R3_7.statement(), () -> appendsTo(Map.of("title", "t")));
    ears.shall(R3_7 + " — an empty field", R3_7.statement(), () -> appendsTo(Map.of("log", "")));
    ears.shall(R3_8, R3_8.statement(), this::storesAnEmptyValue);
    ears.shall(R3_9, R3_9.statement(), this::repeatsWithoutAKey);
    ears.shall(R3_10, R3_10.statement(), this::repeatsAnAppend);
    ears.shall(R3_11, R3_11.statement(), this::returnsTableKeyAndOutcome);
    ears.shall(R3_12 + " — appends to one record", R3_12.statement(), this::keepsParallelAppends);
    ears.shall(R3_12 + " — records without a key", R3_12.statement(), this::keepsParallelRecords);
    ears.shall(R3_12 + " — fields added meanwhile", R3_12.statement(), this::keepsParallelDefinitions);
    ears.shall(R3_13, R3_13.statement(), this::namesExistingTables);
    ears.shall(R3_14, R3_14.statement(), this::namesUndeclaredAndDeclaredFields);
    ears.shall(R3_15 + " — no table", R3_15.statement(),
            () -> Agent.withTodos().store(Map.of("fields", Map.of("title", "t"))).rejectedWith("no table"));
    ears.shall(R3_15 + " — no field", R3_15.statement(),
            () -> Agent.withTodos().store(Map.of("table", "todos", "key", "a")).rejectedWith("no field"));
    for (var key : List.of("a b", "../a", "a/b", "ä", "a.html")) {
        ears.shall(R3_16 + " — " + key, R3_16.statement(), () -> rejectsKey(key));
    }
    ears.shall(R3_17 + " — index", R3_17.statement(), () -> rejectsKey("index"));
    ears.shall(R3_17 + " — a leading -", R3_17.statement(), () -> rejectsKey("-a"));
    ears.shall(R3_18 + " — replaced", R3_18.statement(), () -> Agent.withTodos().store("a", Map.of("title", "\u001B[31mred")).rejectedWith("title"));
    ears.shall(R3_18 + " — appended", R3_18.statement(), () -> Agent.withTodos().append("a", "bell \u0007").rejectedWith("log"));
    ears.shall(R3_19, R3_19.statement(), this::rejectsAnUnreadableRecord);
    ears.shall(R3_20, R3_20.statement(), this::storesNothingWhenRejected);
}

void generatesAKeyFromTheTime() throws IOException {
    var agent = Agent.withTodos();
    var before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    var key = agent.store(Map.of("table", "todos", "fields", Map.of("title", "timed"))).key();
    var generated = LocalDateTime.parse(key, DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"));
    assert !generated.isBefore(before) && !generated.isAfter(LocalDateTime.now()) : "expected the current time but got " + key;
    assert "timed".equals(agent.stored(key).get("title")) : "expected the record under %s but got %s".formatted(key, agent.stored(key));
}

void createsARecordUnderTheKey() throws IOException {
    var agent = Agent.withTodos();
    var fields = Map.of("title", "<b>Duke & friends</b>", "log", "  first\r\n\tsecond\n", "status", "😀 ]]>");
    agent.store("project-x", fields).json();
    assert agent.stored("project-x").equals(fields) : "expected %s but got %s".formatted(fields, agent.stored("project-x"));
}

void doesNotAbbreviateKeys() throws IOException {
    var agent = Agent.withTodos();
    agent.store("java-25", Map.of("title", "old")).json();
    var outcome = agent.store("java", Map.of("title", "new")).outcome();
    assert "created".equals(outcome) : "expected a new record but it was " + outcome;
    assert "old".equals(agent.stored("java-25").get("title")) : "expected 'old' but got " + agent.stored("java-25");
}

void replacesGivenFields() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "t", "status", "open")).json();
    agent.store("a", Map.of("status", "done")).json();
    assert "done".equals(agent.stored("a").get("status")) : "expected done but got " + agent.stored("a");
}

void keepsOtherFields() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "t", "status", "open")).json();
    agent.storeUndeclared("todos", "a", "owner", "duke");
    agent.store("a", Map.of("status", "done")).json();
    var expected = Map.of("title", "t", "status", "done", "owner", "duke");
    assert agent.stored("a").equals(expected) : "expected %s but got %s".formatted(expected, agent.stored("a"));
}

void appendsOnANewLine() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("log", "started")).json();
    agent.append("a", "finished").json();
    assert "started\nfinished".equals(agent.stored("a").get("log")) : "expected two lines but got " + agent.stored("a");
}

void appendsTo(Map<String, String> stored) throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", stored).json();
    agent.append("a", "started").json();
    assert "started".equals(agent.stored("a").get("log")) : "expected 'started' only but got " + agent.stored("a");
}

void storesAnEmptyValue() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "t", "status", "open")).json();
    agent.store("a", Map.of("status", "")).json();
    assert "".equals(agent.stored("a").get("status")) : "expected an empty status but got " + agent.stored("a");
}

void repeatsWithoutAKey() throws IOException {
    var agent = Agent.withTodos();
    Map<String, Object> request = Map.of("table", "todos", "fields", Map.of("title", "same"));
    var keys = Set.of(agent.store(request).key(), agent.store(request).key(), agent.store(request).key());
    var matches = agent.find(Map.of("table", "todos")).matches();
    assert keys.size() == 3 && matches.size() == 3 : "expected three records but got %s and %s".formatted(keys, matches);
}

void repeatsAnAppend() throws IOException {
    var agent = Agent.withTodos();
    agent.append("a", "same").json();
    agent.append("a", "same").json();
    assert "same\nsame".equals(agent.stored("a").get("log")) : "expected the text twice but got " + agent.stored("a");
}

void returnsTableKeyAndOutcome() throws IOException {
    var agent = Agent.withTodos();
    var created = agent.store("a", Map.of("title", "t")).json().toMap();
    var updated = agent.store("a", Map.of("title", "u")).json().toMap();
    assert created.equals(Map.of("table", "todos", "key", "a", "outcome", "created")) : "expected created but got " + created;
    assert updated.equals(Map.of("table", "todos", "key", "a", "outcome", "updated")) : "expected updated but got " + updated;
}

void keepsParallelAppends() throws Exception {
    var agent = Agent.withTodos();
    inParallel(40, number -> agent.append("a", "line " + number).json());
    var lines = agent.stored("a").get("log").toString().lines().sorted().toList();
    var expected = IntStream.range(0, 40).mapToObj(number -> "line " + number).sorted().toList();
    assert lines.equals(expected) : "expected all 40 lines but got %d: %s".formatted(lines.size(), lines);
}

void keepsParallelRecords() throws Exception {
    var agent = Agent.withTodos();
    inParallel(40, number -> agent.store(Map.of("table", "todos", "fields", Map.of("title", "t" + number))).json());
    var matches = agent.find(Map.of("table", "todos")).matches();
    assert matches.size() == 40 : "expected 40 records but got " + matches.size();
}

void keepsParallelDefinitions() throws Exception {
    var agent = Agent.withTodos();
    inParallel(40, number -> {
        agent.define("todos", "field" + number).json();
        agent.store(Map.of("table", "todos", "fields", Map.of("title", "t" + number))).json();
    });
    var fields = agent.define("todos", "title").fields();
    assert fields.size() == 43 : "expected 43 fields but got %d: %s".formatted(fields.size(), fields);
}

void inParallel(int requests, IntConsumer request) throws Exception {
    try (var agents = Executors.newVirtualThreadPerTaskExecutor()) {
        var running = IntStream.range(0, requests)
                .mapToObj(number -> agents.submit(() -> request.accept(number)))
                .toList();
        for (var each : running) {
            each.get();
        }
    }
}

void namesExistingTables() throws IOException {
    var agent = Agent.withTodos();
    agent.define("notes", "title").json();
    agent.store(Map.of("table", "tasks", "fields", Map.of("title", "t"))).rejectedWith("'tasks'", "notes, todos");
}

void namesUndeclaredAndDeclaredFields() throws IOException {
    Agent.withTodos().store("a", Map.of("title", "t", "state", "open"))
            .rejectedWith("undeclared fields: state;", "title, status, log");
}

void rejectsKey(String key) throws IOException {
    var agent = Agent.withTodos();
    agent.store(key, Map.of("title", "t")).rejectedWith("'%s'".formatted(key));
    assert agent.find(Map.of("table", "todos")).matches().isEmpty() : "expected no record for the key " + key;
}

void rejectsAnUnreadableRecord() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "t")).json();
    agent.breakRecord("todos", "a");
    var broken = Files.readString(agent.page("todos", "a"));
    agent.store("a", Map.of("title", "u")).rejectedWith("todos", "'a'", "unreadable");
    assert broken.equals(Files.readString(agent.page("todos", "a"))) : "expected the broken page to stay as it was";
}

void storesNothingWhenRejected() throws IOException {
    var agent = Agent.withTodos();
    agent.store("a", Map.of("title", "t")).json();
    var before = snapshot(agent.datastore());
    agent.store("a", Map.of("title", "changed", "state", "open")).rejectedWith("state");
    agent.store("b", Map.of("title", "\u0000")).rejectedWith("title");
    agent.store(Map.of("table", "tasks", "fields", Map.of("title", "t"))).rejectedWith("tasks");
    assert before.equals(snapshot(agent.datastore())) : "expected an unchanged datastore";
}

Map<Path, String> snapshot(Path datastore) throws IOException {
    try (var files = Files.walk(datastore)) {
        var contents = new TreeMap<Path, String>();
        for (var file : files.filter(Files::isRegularFile).toList()) {
            contents.put(file, Files.readString(file));
        }
        return contents;
    }
}
