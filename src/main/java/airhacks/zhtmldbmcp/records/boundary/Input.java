package airhacks.zhtmldbmcp.records.boundary;

import airhacks.zhtmldbmcp.records.control.Flaws;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/// Arguments sent by an agent. An argument of the wrong shape becomes a flaw instead of an exception,
/// so it is reported together with all others.
record Input(Map<String, Object> arguments, Flaws flaws) {

    static Input of(Map<String, Object> arguments) {
        return new Input(arguments, new Flaws());
    }

    /// Empty if the argument is missing.
    String text(String name) {
        return text(name, this.arguments.get(name));
    }

    /// Without empty texts, because they would match everything.
    List<String> texts(String name) {
        return switch (this.arguments.get(name)) {
            case null -> List.of();
            case List<?> values -> values.stream()
                    .map(value -> text(name, value))
                    .filter(text -> !text.isEmpty())
                    .toList();
            case Object value -> List.of(text(name, value));
        };
    }

    Map<String, String> fields(String name) {
        return switch (this.arguments.get(name)) {
            case null -> Map.of();
            case Map<?, ?> values -> fields(values);
            case Object _ -> {
                this.flaws.add("invalid '%s': expected an object with field names and their values".formatted(name));
                yield Map.of();
            }
        };
    }

    Map<String, String> fields(Map<?, ?> values) {
        var fields = new LinkedHashMap<String, String>();
        values.forEach((field, value) -> fields.put(Objects.toString(field), text(Objects.toString(field), value)));
        return fields;
    }

    String text(String name, Object value) {
        return switch (value) {
            case null -> "";
            case String text -> text;
            case Number number -> number.toString();
            case Boolean flag -> flag.toString();
            default -> {
                this.flaws.add("invalid '%s': expected a text".formatted(name));
                yield "";
            }
        };
    }
}
