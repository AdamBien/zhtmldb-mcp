package airhacks.zhtmldbmcp.records.control;

import airhacks.zhtmldbmcp.records.entity.Record;
import airhacks.zhtmldbmcp.records.entity.Table;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public interface Records {

    DateTimeFormatter GENERATED_KEY = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");

    enum Outcome {
        CREATED, UPDATED
    }

    record Stored(String table, String key, Outcome outcome) {}

    /// An empty key requests a generated one.
    static Stored store(String tableName, String key, Map<String, String> replaced, Map<String, String> appended, Flaws flaws)
            throws IOException {
        var table = Tables.existing(tableName, flaws);
        if (!key.isEmpty()) {
            Names.check("key", key, flaws);
        }
        if (replaced.isEmpty() && appended.isEmpty()) {
            flaws.add("no field given: a record needs at least one");
        }
        var given = Stream.of(replaced, appended).map(Map::keySet).flatMap(Set::stream).distinct().toList();
        table.ifPresent(existing -> checkDeclared(existing, given, flaws));
        Stream.of(replaced, appended).forEach(values -> checkValues(values, flaws));
        flaws.reject();
        return Datastore.exclusively(() -> store(tableName, key, replaced, appended));
    }

    static void checkDeclared(Table table, List<String> given, Flaws flaws) {
        var undeclared = table.undeclared(given);
        if (!undeclared.isEmpty()) {
            flaws.add("undeclared fields: %s; declared fields of '%s': %s; use define-table to add a field".formatted(
                    Names.listed(undeclared), table.name(), Names.listed(table.fields())));
        }
    }

    static void checkValues(Map<String, String> values, Flaws flaws) {
        values.entrySet().stream()
                .filter(field -> !Page.canHold(field.getValue()))
                .map(field -> "invalid value of field '%s': it contains a control character".formatted(field.getKey()))
                .forEach(flaws::add);
    }

    /// Looks up the table again: another process may have added fields before the lock was granted.
    static Stored store(String tableName, String requestedKey, Map<String, String> replaced, Map<String, String> appended)
            throws IOException {
        var table = Datastore.table(tableName).orElseThrow(() -> new NoSuchFileException(tableName));
        var keys = Datastore.keys(table);
        var key = requestedKey.isEmpty() ? generatedKey(keys) : requestedKey;
        var exists = keys.contains(key);
        var record = exists ? readable(table, key) : Record.empty(table.name(), key);
        Datastore.save(table, record.replace(replaced).append(appended));
        return new Stored(table.name(), key, exists ? Outcome.UPDATED : Outcome.CREATED);
    }

    static String generatedKey(List<String> keys) {
        var now = LocalDateTime.now().format(GENERATED_KEY);
        return Stream.concat(Stream.of(now), IntStream.iterate(2, number -> number + 1).mapToObj(number -> now + "-" + number))
                .filter(key -> !keys.contains(key))
                .findFirst()
                .orElseThrow();
    }

    static Record read(String tableName, String key, Flaws flaws) throws IOException {
        var table = Tables.existing(tableName, flaws);
        if (key.isEmpty()) {
            flaws.add("no key given");
        } else if (table.isPresent() && !Datastore.keys(table.get()).contains(key)) {
            flaws.add("no record with exactly the key '%s' in table '%s', use find-records to look up the key".formatted(key, tableName));
        }
        flaws.reject();
        return readable(table.orElseThrow(), key);
    }

    static Record readable(Table table, String key) {
        return Datastore.record(table, key)
                .orElseThrow(() -> new IllegalArgumentException(
                        "the record '%s' of table '%s' is unreadable, the data owner has to repair it".formatted(key, table.name())));
    }
}
