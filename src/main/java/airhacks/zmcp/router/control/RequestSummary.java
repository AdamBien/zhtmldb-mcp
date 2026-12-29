package airhacks.zmcp.router.control;

import java.time.Duration;
import java.util.Optional;

import org.json.JSONObject;

/// Describes a request in one line for the console. Leaves out arguments, results and error messages,
/// because they contain the data of the user.
public interface RequestSummary {

    int MAXIMUM_LENGTH = 100;

    static String of(String message, Optional<JSONObject> response, Duration duration) {
        return "%s %d ms%s".formatted(
                printable(request(message)),
                duration.toMillis(),
                response.map(RequestSummary::failure).orElse(""));
    }

    /// The method, and what it is applied to: the name of a tool or prompt, or the URI of a resource.
    static String request(String message) {
        try {
            var json = new JSONObject(message);
            var params = Optional.ofNullable(json.optJSONObject("params")).orElseGet(JSONObject::new);
            var target = params.optString("name", params.optString("uri"));
            return "%s %s".formatted(json.optString("method"), target).strip();
        } catch (IllegalArgumentException notJSON) {
            return "invalid message";
        }
    }

    static String failure(JSONObject response) {
        var error = response.optJSONObject("error");
        if (error != null) {
            return " failed: " + error.optInt("code");
        }
        var result = response.optJSONObject("result");
        return result != null && result.optBoolean("isError") ? " failed" : "";
    }

    /// The client chooses the text, so it could contain line breaks or control the terminal.
    static String printable(String text) {
        var printable = text.replaceAll("\\p{Cc}", "?");
        return printable.length() > MAXIMUM_LENGTH ? printable.substring(0, MAXIMUM_LENGTH) + "..." : printable;
    }
}
