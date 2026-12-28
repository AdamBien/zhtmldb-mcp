package airhacks.zhtmldbmcp.prompts.control;

import airhacks.zhtmldbmcp.prompts.entity.Prompt;
import airhacks.zhtmldbmcp.records.control.Tables;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/// All prompts of the datastore, as it is at the moment of a request.
public record Catalog(List<Tables.Found> tables, StoredPrompts stored) {

    public static Catalog current() throws IOException {
        var tables = Tables.all();
        return new Catalog(tables, StoredPrompts.of(tables));
    }

    public List<Prompt> offered() {
        return Stream.concat(this.stored.usable().stream(), derived()).toList();
    }

    Stream<Prompt> derived() {
        return this.tables.stream().flatMap(Catalog::derived);
    }

    static Stream<Prompt> derived(Tables.Found table) {
        return switch (table) {
            case Tables.Readable readable -> Action.prompts(readable.table()).stream();
            case Tables.Unreadable _ -> Stream.empty();
        };
    }

    public Prompt named(String name) {
        return offered().stream()
                .filter(prompt -> prompt.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(rejection(name)));
    }

    String rejection(String name) {
        if (name.isBlank()) {
            return "no prompt given, " + offeredNames();
        }
        return brokenTable(name)
                .or(() -> unusable(name))
                .orElseGet(() -> unknown(name));
    }

    Optional<String> brokenTable(String name) {
        return this.tables.stream()
                .filter(Tables.Unreadable.class::isInstance)
                .map(Tables.Unreadable.class::cast)
                .filter(table -> Action.reserves(table.name(), name))
                .findFirst()
                .map(table -> "the prompt '%s' is not available: %s".formatted(name, Reason.of(table)));
    }

    Optional<String> unusable(String name) {
        return Optional.ofNullable(this.stored.unusable().get(name))
                .map(flaw -> "the stored prompt '%s' cannot be used: %s".formatted(name, flaw));
    }

    /// While the stored prompts are unavailable, the requested one may be among them.
    String unknown(String name) {
        var unavailable = this.stored.unavailable().map("; stored prompts are not available: "::concat).orElse("");
        return "unknown prompt '%s', %s%s".formatted(name, offeredNames(), unavailable);
    }

    String offeredNames() {
        var names = offered().stream().map(Prompt::name).collect(Collectors.joining(", "));
        return "offered prompts: " + (names.isEmpty() ? "none" : names);
    }
}
