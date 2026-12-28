package airhacks.zhtmldbmcp.records.control;

import airhacks.zhtmldbmcp.records.entity.Table;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public interface Tables {

    enum Outcome {
        CREATED, EXTENDED, UNCHANGED
    }

    record Listed(Table table, int records) {}

    record Defined(Table table, Outcome outcome) {}

    /// A table as found in the datastore, whether its declared fields are readable or not.
    sealed interface Found {
        String name();
    }

    record Readable(Table table) implements Found {

        @Override
        public String name() {
            return this.table.name();
        }
    }

    record Unreadable(String name, IOException cause) implements Found {}

    /// All tables by name. Unlike [#list()], one broken table does not hide the others.
    static List<Found> all() throws IOException {
        return Datastore.tableNames().stream()
                .map(Tables::found)
                .flatMap(Optional::stream)
                .toList();
    }

    static Optional<Found> found(String name) {
        try {
            return Datastore.table(name).map(Readable::new);
        } catch (IOException unreadable) {
            return Optional.of(new Unreadable(name, unreadable));
        }
    }

    static List<Listed> list() throws IOException {
        var listed = Stream.<Listed>builder();
        for (var table : Datastore.tables()) {
            listed.add(new Listed(table, Datastore.keys(table).size()));
        }
        return listed.build().toList();
    }

    static Defined define(String name, List<String> fields, Flaws flaws) throws IOException {
        if (name.isEmpty()) {
            flaws.add("no table given");
        } else {
            Names.check("table name", name, flaws);
        }
        if (fields.isEmpty()) {
            flaws.add("no field given: a table needs at least one");
        }
        fields.forEach(field -> Names.check("field name", field, flaws));
        flaws.reject();
        return Datastore.exclusively(() -> define(name, fields));
    }

    static Defined define(String name, List<String> fields) throws IOException {
        var existing = Datastore.table(name);
        var defined = existing.orElseGet(() -> new Table(name, List.of())).declare(fields);
        if (existing.filter(defined::equals).isPresent()) {
            return new Defined(defined, Outcome.UNCHANGED);
        }
        Datastore.save(defined);
        return new Defined(defined, existing.isPresent() ? Outcome.EXTENDED : Outcome.CREATED);
    }

    /// The requested table; without it, the flaw names the tables an agent can use instead.
    static Optional<Table> existing(String name, Flaws flaws) throws IOException {
        if (name.isEmpty()) {
            flaws.add("no table given");
            return Optional.empty();
        }
        var table = Datastore.table(name);
        if (table.isEmpty()) {
            flaws.add("unknown table '%s', existing tables: %s".formatted(name, Names.listed(Datastore.tableNames())));
        }
        return table;
    }
}
