package airhacks.zhtmldbmcp.records.entity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SequencedMap;
import java.util.TreeSet;

/// One entry in a table. Changes return a new record, so a rejected request leaves nothing half changed.
public record Record(String table, String key, SequencedMap<String, String> fields) {

    public static Record empty(String table, String key) {
        return new Record(table, key, new LinkedHashMap<>());
    }

    public Record replace(Map<String, String> given) {
        var changed = new LinkedHashMap<>(this.fields);
        changed.putAll(given);
        return new Record(this.table, this.key, changed);
    }

    /// Appends below the stored value; a missing or empty field takes the text as it is.
    public Record append(Map<String, String> given) {
        var changed = new LinkedHashMap<>(this.fields);
        given.forEach((field, text) -> changed.merge(field, text, Record::below));
        return new Record(this.table, this.key, changed);
    }

    static String below(String stored, String text) {
        return stored.isEmpty() ? text : stored + "\n" + text;
    }

    /// Declared fields first, in their declared order, then all others by name.
    public Record arranged(List<String> declared) {
        var names = new TreeSet<>(this.fields.keySet());
        var arranged = new LinkedHashMap<String, String>();
        declared.stream()
                .filter(names::remove)
                .forEach(field -> arranged.put(field, this.fields.get(field)));
        names.forEach(field -> arranged.put(field, this.fields.get(field)));
        return new Record(this.table, this.key, arranged);
    }

    public boolean mentions(String text) {
        return contains(this.key, text) || this.fields.values().stream().anyMatch(value -> contains(value, text));
    }

    public boolean mentions(String field, String text) {
        return this.fields.containsKey(field) && contains(this.fields.get(field), text);
    }

    static boolean contains(String value, String text) {
        return value.toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT));
    }
}
