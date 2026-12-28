package airhacks.zhtmldbmcp.prompts.control;

import airhacks.zhtmldbmcp.prompts.entity.Prompt;
import airhacks.zhtmldbmcp.records.entity.Table;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/// Common work on a table, in the order the prompts are listed. The requests are written in the voice
/// of the person who picks the prompt.
enum Action {
    ADD("Add a record to the table %s", "What to store",
            """
            Store a new record in the table `%s` with the tool store-record. \
            Do not search for a similar record first.""",
            "Store this:",
            "Use our conversation to find out what to store, and ask me about missing information."),
    FIND("Find something in the table %s", "What to look for",
            """
            Search the table `%s` with the tool find-records, and answer me with what you find.""",
            "Look for this:",
            "Use our conversation to find out what to look for, and ask me about missing information."),
    SUMMARIZE("Summarize the table %s", "The focus of the summary; the whole table if missing",
            """
            Read the records of the table `%s` with the tool find-records, and summarize them for me. \
            Read long values that are cut with the tool read-record.""",
            "Use this as the focus of the summary:",
            "Cover the whole table."),
    UPDATE("Update a record of the table %s", "What to change",
            """
            Find the record I mean in the table `%s` with the tool find-records, and change it with the \
            tool store-record under its existing key. If several records fit, show them to me and ask \
            which one I mean. If no record fits, tell me and ask me how to continue. Do not add a record.""",
            "Change this:",
            "Use our conversation to find out what to change, and ask me about missing information.");

    String description;
    String optionalText;
    String instructions;
    String given;
    String missing;

    Action(String description, String optionalText, String instructions, String given, String missing) {
        this.description = description;
        this.optionalText = optionalText;
        this.instructions = instructions;
        this.given = given;
        this.missing = missing;
    }

    /// Agents cannot store anything in a table without declared fields.
    static List<Prompt> prompts(Table table) {
        var possible = table.fields().isEmpty() ? Stream.of(FIND, SUMMARIZE) : Stream.of(values());
        return possible.map(action -> action.prompt(table)).toList();
    }

    static boolean reserves(String table, String promptName) {
        return Stream.of(values()).anyMatch(action -> action.promptName(table).equals(promptName));
    }

    String promptName(String table) {
        return table + "-" + name().toLowerCase(Locale.ROOT);
    }

    Prompt prompt(Table table) {
        var task = Prompt.paragraphs(this.instructions.formatted(table.name()), fields(table));
        return new Prompt(promptName(table.name()), this.description.formatted(table.name()), this.optionalText,
                Prompt.paragraphs(task, this.given), Prompt.paragraphs(task, this.missing));
    }

    static String fields(Table table) {
        return table.fields().isEmpty()
                ? "The table has no declared fields."
                : "Declared fields of the table: %s.".formatted(String.join(", ", table.fields()));
    }
}
