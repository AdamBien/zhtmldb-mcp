package airhacks.zhtmldbmcp.records.control;

import airhacks.zhtmldbmcp.records.control.Datastore.Contents;
import airhacks.zhtmldbmcp.records.entity.Record;
import airhacks.zhtmldbmcp.records.entity.Table;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public interface Search {

    record Unreadable(String table, String key) {}

    record Found(List<Record> records, List<Unreadable> unreadable) {}

    /// An empty table name searches all tables. The texts match any field, the values of `fields` only
    /// the field they are given for.
    static Found find(String tableName, List<String> texts, Map<String, String> fields, Flaws flaws) throws IOException {
        if (tableName.isEmpty() && texts.isEmpty() && fields.isEmpty()) {
            flaws.add("neither a table nor a term given: a search needs at least one of them");
        }
        var searched = searched(tableName, flaws);
        var stored = searched.stream().flatMap(Search::knownFields).distinct().toList();
        var unknown = fields.keySet().stream().filter(field -> !stored.contains(field)).toList();
        if (!unknown.isEmpty() && tableName.isEmpty()) {
            flaws.add("unknown in all tables: " + Names.listed(unknown));
        }
        if (!unknown.isEmpty() && !searched.isEmpty() && !tableName.isEmpty()) {
            flaws.add("unknown fields: %s; fields of '%s': %s".formatted(Names.listed(unknown), tableName, Names.listed(stored)));
        }
        flaws.reject();
        var matching = searched.stream()
                .map(Contents::records)
                .flatMap(List::stream)
                .filter(record -> matches(record, texts, fields))
                .toList();
        return new Found(matching, searched.stream().flatMap(Search::unreadable).toList());
    }

    static List<Contents> searched(String tableName, Flaws flaws) throws IOException {
        var tables = tableName.isEmpty() ? Datastore.tables() : Tables.existing(tableName, flaws).stream().toList();
        var contents = Stream.<Contents>builder();
        for (Table table : tables) {
            contents.add(Datastore.contents(table));
        }
        return contents.build().toList();
    }

    /// Declared fields, then the ones only the records carry.
    static Stream<String> knownFields(Contents contents) {
        var stored = contents.records().stream().flatMap(record -> record.fields().keySet().stream());
        return Stream.concat(contents.table().fields().stream(), stored);
    }

    static boolean matches(Record record, List<String> texts, Map<String, String> fields) {
        return texts.stream().allMatch(record::mentions)
                && fields.entrySet().stream().allMatch(field -> record.mentions(field.getKey(), field.getValue()));
    }

    static Stream<Unreadable> unreadable(Contents contents) {
        return contents.unreadable().stream().map(key -> new Unreadable(contents.table().name(), key));
    }
}
