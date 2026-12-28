package airhacks.zhtmldbmcp.records.boundary;

import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;

import airhacks.zhtmldbmcp.records.Requirement;
import airhacks.zhtmldbmcp.records.control.Search;
import airhacks.zhtmldbmcp.records.entity.Record;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import org.json.JSONWriter;

public class FindRecords implements Function<Map<String, Object>, Map<String, String>> {

    static final int SHOWN_CHARACTERS = 200;

    public static final Map<String, String> TOOL_SPEC = Map.of(
            "name", "find-records",
            "description", """
                    Finds stored records. A term matches any part of a value, ignoring case, and a record \
                    has to match all terms. Without a table, all tables are searched; with a table and no \
                    term, all its records are returned. Every match is returned with all its fields, so \
                    narrow the search in large tables. Values longer than 200 characters are cut and their \
                    fields listed under "cut"; read-record returns them in full.""",
            "inputSchema", """
                    {
                        "type": "object",
                        "properties": {
                            "table": {
                                "type": "string",
                                "description": "Table to search; all tables if missing"
                            },
                            "terms": {
                                "type": "array",
                                "items": { "type": "string" },
                                "description": "Texts to look for in the key and in every field"
                            },
                            "fields": {
                                "type": "object",
                                "additionalProperties": { "type": "string" },
                                "description": "Texts to look for in one field only, e.g. {\\"status\\": \\"open\\"}; an empty text finds every record that has the field"
                            }
                        },
                        "additionalProperties": false
                    }
                    """);

    @Override
    @Requirement({R4_1, R4_2, R4_3, R4_4, R4_5, R4_6, R4_7, R4_8, R4_9, R4_10, R4_11, R4_12, R4_13, R4_14, R4_15,
            R4_16, R4_17, R4_18, R6_1, R6_2})
    public Map<String, String> apply(Map<String, Object> arguments) {
        return Answer.toReading(json -> records(json, Input.of(arguments)));
    }

    JSONWriter records(JSONWriter json, Input input) throws IOException {
        var found = Search.find(input.text("table"), input.texts("terms"), input.fields("fields"), input.flaws());
        json.object();
        if (found.records().isEmpty()) {
            json.key("message").value("no record was found");
        }
        json.key("records").array();
        found.records().forEach(record -> match(json, record));
        json.endArray();
        if (!found.unreadable().isEmpty()) {
            json.key("unreadable").array();
            found.unreadable().forEach(record -> unreadable(json, record));
            json.endArray();
        }
        return json.endObject();
    }

    void match(JSONWriter json, Record record) {
        Answer.record(json.object(), record, this::shown);
        var cut = record.fields().entrySet().stream()
                .filter(field -> !shown(field.getValue()).equals(field.getValue()))
                .map(Map.Entry::getKey)
                .toList();
        if (!cut.isEmpty()) {
            Answer.texts(json, "cut", cut);
        }
        json.endObject();
    }

    static void unreadable(JSONWriter json, Search.Unreadable record) {
        json.object().key("table").value(record.table()).key("key").value(record.key()).endObject();
    }

    /// Counts code points, so a cut never splits a character such as an emoji.
    String shown(String value) {
        return value.codePointCount(0, value.length()) <= SHOWN_CHARACTERS
                ? value
                : value.substring(0, value.offsetByCodePoints(0, SHOWN_CHARACTERS));
    }
}
