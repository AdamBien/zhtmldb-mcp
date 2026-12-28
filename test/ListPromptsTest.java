import static airhacks.zhtmldbmcp.prompts.Requirement.Rn.*;
import airhacks.zears.Ears;
import airhacks.zhtmldbmcp.prompts.boundary.Prompts;
import airhacks.zhtmldbmcp.prompts.entity.Prompt;

void main() {
    Ears.verify(ears -> {
        listThePrompts(ears);
        offerStoredPrompts(ears);
    });
}

/// R1: List the prompts
void listThePrompts(Ears ears) {
    ears.shall(R1_1, R1_1.statement(), this::returnsNamesAndDescriptions);
    ears.shall(R1_2, R1_2.statement(), this::describesTheOptionalText);
    ears.shall(R1_3, R1_3.statement(), () -> offers(Agent.withTodos(), "todos-add", "todos-find", "todos-summarize", "todos-update"));
    ears.shall(R1_4, R1_4.statement(), this::offersNoChangesWithoutDeclaredFields);
    ears.shall(R1_5, R1_5.statement(), () -> offers(withBrokenTodos()));
    ears.shall(R1_6, R1_6.statement(), this::offersThePromptsOfOtherTables);
    ears.shall(R1_7, R1_7.statement(), this::ordersThePrompts);
    ears.shall(R1_8, R1_8.statement(), this::ordersThePrompts);
    ears.shall(R1_9, R1_9.statement(), this::ordersThePrompts);
    ears.shall(R1_10, R1_10.statement(), this::ordersThePrompts);
    ears.shall(R1_11 + " — a new table", R1_11.statement(), this::offersThePromptsOfANewTable);
    ears.shall(R1_11 + " — declared fields", R1_11.statement(), this::offersChangesOnceFieldsAreDeclared);
    ears.shall(R1_12 + " — no datastore", R1_12.statement(), () -> offers(Agent.start()));
    ears.shall(R1_12 + " — an empty datastore", R1_12.statement(), this::offersNothingInAnEmptyDatastore);
}

/// The prompts of the datastore chosen last.
List<String> offered() {
    return Prompts.listPrompts().stream().map(Prompt::name).toList();
}

void offers(Agent agent, String... expected) {
    assert offered().equals(List.of(expected)) : "expected %s but got %s".formatted(List.of(expected), offered());
}

Agent withBrokenTodos() throws IOException {
    var agent = Agent.withTodos();
    agent.breakTable("todos");
    return agent;
}

/// Declares no fields, as a table created by hand.
void removeDeclaredFields(Agent agent, String table) throws IOException {
    var index = agent.page(table, "index");
    Files.writeString(index, Files.readString(index).replaceAll("<p>columns: .*</p>", ""));
}

Prompt prompt(String name) {
    return Prompts.listPrompts().stream()
            .filter(prompt -> prompt.name().equals(name))
            .findFirst()
            .orElseThrow(() -> new AssertionError("expected %s but got %s".formatted(name, offered())));
}

void returnsNamesAndDescriptions() throws IOException {
    Agent.withTodos();
    var descriptions = Prompts.listPrompts().stream().map(Prompt::description).distinct().toList();
    assert descriptions.size() == 4 : "expected a description for each prompt but got " + descriptions;
    assert descriptions.stream().allMatch(description -> description.contains("todos")) : "expected the table in " + descriptions;
}

void describesTheOptionalText() throws IOException {
    withPrompt("review", Map.of("text", "Review everything."));
    var undescribed = Prompts.listPrompts().stream().filter(prompt -> prompt.optionalText().isBlank()).toList();
    assert undescribed.isEmpty() : "expected the meaning of the text but got " + undescribed;
}

void offersNoChangesWithoutDeclaredFields() throws IOException {
    var agent = Agent.withTodos();
    removeDeclaredFields(agent, "todos");
    offers(agent, "todos-find", "todos-summarize");
}

void offersThePromptsOfOtherTables() throws IOException {
    var agent = withBrokenTodos();
    agent.define("notes", "title").json();
    offers(agent, "notes-add", "notes-find", "notes-summarize", "notes-update");
}

void ordersThePrompts() throws IOException {
    var agent = withPrompt("zoom", Map.of("text", "Zoom in."));
    agent.store(Map.of("table", "prompts", "key", "ask", "fields", Map.of("text", "Ask me."))).json();
    agent.define("notes", "title").json();
    offers(agent, "ask", "zoom",
            "notes-add", "notes-find", "notes-summarize", "notes-update",
            "prompts-add", "prompts-find", "prompts-summarize", "prompts-update",
            "todos-add", "todos-find", "todos-summarize", "todos-update");
}

void offersThePromptsOfANewTable() throws IOException {
    var agent = Agent.withTodos();
    assert offered().size() == 4 : "expected only todos but got " + offered();
    agent.define("notes", "title").json();
    assert offered().contains("notes-add") : "expected notes-add but got " + offered();
}

void offersChangesOnceFieldsAreDeclared() throws IOException {
    var agent = Agent.withTodos();
    removeDeclaredFields(agent, "todos");
    assert !offered().contains("todos-add") : "expected no todos-add but got " + offered();
    agent.define("todos", "title").json();
    assert offered().contains("todos-add") : "expected todos-add but got " + offered();
}

void offersNothingInAnEmptyDatastore() throws IOException {
    var agent = Agent.start();
    Files.createDirectories(agent.datastore());
    offers(agent);
}

/// R2: Offer stored prompts
void offerStoredPrompts(Ears ears) {
    ears.shall(R2_1, R2_1.statement(), () -> offersStored("review", Map.of("description", "Review", "text", "Review everything.")));
    ears.shall(R2_2, R2_2.statement(), () -> offers(Agent.withTodos(), "todos-add", "todos-find", "todos-summarize", "todos-update"));
    ears.shall(R2_3, R2_3.statement(), this::offersPromptsForTheTableOfPrompts);
    ears.shall(R2_4, R2_4.statement(), () -> offersStored("weekly-Review_2", Map.of("text", "Review the week.")));
    ears.shall(R2_5 + " — described", R2_5.statement(), () -> describes(Map.of("description", "The week", "text", "Go."), "stored: The week"));
    ears.shall(R2_5 + " — not described", R2_5.statement(), () -> describes(Map.of("text", "Go."), "stored: Go."));
    ears.shall(R2_6, R2_6.statement(), () -> describes(Map.of("description", "Größe & <Maß>", "text", "Go."), "stored: Größe & <Maß>"));
    ears.shall(R2_7 + " — missing", R2_7.statement(), () -> describes(Map.of("text", "First.\nSecond."), "stored: First."));
    ears.shall(R2_7 + " — empty", R2_7.statement(), () -> describes(Map.of("description", "", "text", "First.\nSecond."), "stored: First."));
    ears.shall(R2_7 + " — leading empty line", R2_7.statement(), () -> describes(Map.of("text", "\nFirst.\nSecond."), "stored: First."));
    ears.shall(R2_8, R2_8.statement(), this::hidesAnUnreadablePrompt);
    ears.shall(R2_9 + " — missing", R2_9.statement(), () -> hides("review", Map.of("description", "Review")));
    ears.shall(R2_9 + " — empty", R2_9.statement(), () -> hides("review", Map.of("description", "Review", "text", "")));
    for (var name : List.of("todos-add", "todos-find", "todos-summarize", "todos-update", "prompts-add")) {
        ears.shall(R2_10 + " — " + name, R2_10.statement(), () -> reserves(name));
    }
    ears.shall(R2_10 + " — no such table", R2_10.statement(), () -> offersStored("tasks-add", Map.of("text", "Add a task.")));
    ears.shall(R2_10 + " — no such action", R2_10.statement(), () -> offersStored("todos-quick-add", Map.of("text", "Add quickly.")));
    ears.shall(R2_11 + " — no derived prompt offered", R2_11.statement(), this::hidesReservedNamesWithoutDerivedPrompt);
    ears.shall(R2_11 + " — table defined later", R2_11.statement(), this::hidesNamesReservedLater);
    ears.shall(R2_12, R2_12.statement(), this::hidesStoredPromptsOfABrokenTable);
}

Agent withPrompt(String name, Map<String, String> fields) throws IOException {
    var agent = Agent.withTodos();
    agent.define("prompts", "description", "text").json();
    agent.store(Map.of("table", "prompts", "key", name, "fields", fields)).json();
    return agent;
}

void offersStored(String name, Map<String, String> fields) throws IOException {
    withPrompt(name, fields);
    assert offered().getFirst().equals(name) : "expected %s but got %s".formatted(name, offered());
}

void offersPromptsForTheTableOfPrompts() throws IOException {
    withPrompt("review", Map.of("text", "Review everything."));
    var expected = List.of("prompts-add", "prompts-find", "prompts-summarize", "prompts-update");
    assert offered().containsAll(expected) : "expected %s but got %s".formatted(expected, offered());
}

void describes(Map<String, String> fields, String expected) throws IOException {
    withPrompt("review", fields);
    var description = prompt("review").description();
    assert expected.equals(description) : "expected '%s' but got '%s'".formatted(expected, description);
}

void hidesAnUnreadablePrompt() throws IOException {
    var agent = withPrompt("review", Map.of("text", "Review everything."));
    agent.store(Map.of("table", "prompts", "key", "ask", "fields", Map.of("text", "Ask me."))).json();
    agent.breakRecord("prompts", "review");
    assert !offered().contains("review") : "expected no review but got " + offered();
    assert offered().getFirst().equals("ask") : "expected the readable prompt but got " + offered();
}

void hides(String name, Map<String, String> fields) throws IOException {
    withPrompt(name, fields);
    assert !offered().contains(name) : "expected no %s but got %s".formatted(name, offered());
}

void reserves(String name) throws IOException {
    withPrompt(name, Map.of("text", "Taken over."));
    var matching = Prompts.listPrompts().stream().filter(prompt -> prompt.name().equals(name)).toList();
    assert matching.size() == 1 : "expected one %s but got %s".formatted(name, matching);
    assert !matching.getFirst().description().startsWith("stored: ") : "expected the derived prompt but got " + matching;
}

void hidesReservedNamesWithoutDerivedPrompt() throws IOException {
    var agent = withPrompt("todos-add", Map.of("text", "Taken over."));
    removeDeclaredFields(agent, "todos");
    assert !offered().contains("todos-add") : "expected no todos-add but got " + offered();
    agent.breakTable("todos");
    assert !offered().contains("todos-add") : "expected no todos-add but got " + offered();
}

void hidesNamesReservedLater() throws IOException {
    var agent = withPrompt("tasks-add", Map.of("text", "Add a task."));
    agent.define("tasks", "title").json();
    var description = prompt("tasks-add").description();
    assert !description.startsWith("stored: ") : "expected the derived prompt but got " + description;
}

void hidesStoredPromptsOfABrokenTable() throws IOException {
    var agent = withPrompt("review", Map.of("text", "Review everything."));
    agent.breakTable("prompts");
    offers(agent, "todos-add", "todos-find", "todos-summarize", "todos-update");
}
