package airhacks.zhtmldbmcp.records.boundary;

import airhacks.zhtmldbmcp.records.entity.Record;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.json.JSONWriter;

/// Answers of the tools: JSON when a request succeeds, a text the agent can act on when it fails.
interface Answer {

    interface Request {
        JSONWriter answer(JSONWriter json) throws IOException;
    }

    static Map<String, String> toReading(Request request) {
        return to(request, "the datastore cannot be read");
    }

    static Map<String, String> toChange(Request request) {
        return to(request, "nothing was stored, the datastore cannot be written");
    }

    static Map<String, String> to(Request request, String failure) {
        try {
            var json = new StringBuilder();
            request.answer(new JSONWriter(json));
            return Map.of("content", json.toString());
        } catch (IllegalArgumentException rejection) {
            return failed(rejection.getMessage());
        } catch (IOException | UncheckedIOException unavailable) {
            return failed("%s: %s".formatted(failure, reason(unavailable)));
        }
    }

    static Map<String, String> failed(String message) {
        return Map.of("content", message, "error", "true");
    }

    /// Includes the type, because the message of many file system exceptions is only the path.
    static String reason(Exception unavailable) {
        var origin = unavailable instanceof UncheckedIOException wrapped ? wrapped.getCause() : unavailable;
        return "%s: %s".formatted(origin.getClass().getSimpleName(), origin.getMessage());
    }

    static String outcome(Enum<?> outcome) {
        return outcome.name().toLowerCase(Locale.ROOT);
    }

    static JSONWriter texts(JSONWriter json, String name, List<String> texts) {
        json.key(name).array();
        texts.forEach(json::value);
        return json.endArray();
    }

    /// Writes the values as the given function returns them.
    static JSONWriter record(JSONWriter json, Record record, UnaryOperator<String> shown) {
        json.key("table").value(record.table()).key("key").value(record.key()).key("fields").object();
        record.fields().forEach((field, value) -> json.key(field).value(shown.apply(value)));
        return json.endObject();
    }
}
