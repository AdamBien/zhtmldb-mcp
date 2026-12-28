package airhacks.zhtmldbmcp.prompts.control;

import airhacks.zhtmldbmcp.prompts.entity.Prompt;
import airhacks.zhtmldbmcp.records.control.Flaws;
import airhacks.zhtmldbmcp.records.control.Search;
import airhacks.zhtmldbmcp.records.control.Tables;
import airhacks.zhtmldbmcp.records.entity.Record;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/// The prompts kept in the table `prompts`. An unusable one is known by its name, with the reason;
/// `unavailable` tells why none of them can be offered.
record StoredPrompts(List<Prompt> usable, Map<String, String> unusable, Optional<String> unavailable) {

    static final String TABLE = "prompts";
    static final String DESCRIPTION = "description";
    static final String TEXT = "text";

    /// An agent may have written the prompt, so the person has to be able to tell.
    static final String MARK = "stored: ";

    static StoredPrompts of(List<Tables.Found> tables) {
        var table = tables.stream().filter(found -> found.name().equals(TABLE)).findFirst();
        return switch (table.orElse(null)) {
            case null -> new StoredPrompts(List.of(), Map.of(), Optional.empty());
            case Tables.Readable _ -> read(tables);
            case Tables.Unreadable broken -> unavailable(Reason.of(broken));
        };
    }

    static StoredPrompts unavailable(String reason) {
        return new StoredPrompts(List.of(), Map.of(), Optional.of(reason));
    }

    static StoredPrompts read(List<Tables.Found> tables) {
        try {
            return from(Search.find(TABLE, List.of(), Map.of(), new Flaws()), tables);
        } catch (IOException unreadable) {
            return unavailable(Reason.of(unreadable));
        }
    }

    static StoredPrompts from(Search.Found found, List<Tables.Found> tables) {
        var usable = new ArrayList<Prompt>();
        var unusable = new TreeMap<String, String>();
        found.unreadable().forEach(record -> unusable.put(record.key(), "its record is unreadable"));
        for (var record : found.records()) {
            flaw(record, tables).ifPresentOrElse(flaw -> unusable.put(record.key(), flaw), () -> usable.add(prompt(record)));
        }
        return new StoredPrompts(usable, unusable, Optional.empty());
    }

    static Optional<String> flaw(Record record, List<Tables.Found> tables) {
        if (value(record, TEXT).isBlank()) {
            return Optional.of("its field '%s' is missing or empty".formatted(TEXT));
        }
        return tables.stream()
                .map(Tables.Found::name)
                .filter(table -> Action.reserves(table, record.key()))
                .findFirst()
                .map("its name is reserved for the table '%s'"::formatted);
    }

    static Prompt prompt(Record record) {
        var text = value(record, TEXT);
        return new Prompt(record.key(), MARK + description(record), "Added after the stored text", text, text);
    }

    static String description(Record record) {
        var description = value(record, DESCRIPTION);
        return description.isBlank() ? firstLine(value(record, TEXT)) : description;
    }

    static String firstLine(String text) {
        return text.strip().lines().findFirst().orElseThrow();
    }

    static String value(Record record, String field) {
        return record.fields().getOrDefault(field, "");
    }
}
