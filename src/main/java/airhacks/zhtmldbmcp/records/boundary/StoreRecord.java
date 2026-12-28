package airhacks.zhtmldbmcp.records.boundary;

import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;

import airhacks.zhtmldbmcp.records.Requirement;
import airhacks.zhtmldbmcp.records.control.Records;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import org.json.JSONWriter;

public class StoreRecord implements Function<Map<String, Object>, Map<String, String>> {

    public static final Map<String, String> TOOL_SPEC = Map.of(
            "name", "store-record",
            "description", """
                    Stores a record in an existing table, so it survives this session. An existing key \
                    updates that record: given fields are replaced or appended to, all others are kept. \
                    Without a key, every call creates another record under a generated key, so give a key \
                    if you may repeat the call or want to update the record later. Returns the table, the \
                    key and whether the record was created or updated.""",
            "inputSchema", """
                    {
                        "type": "object",
                        "properties": {
                            "table": {
                                "type": "string",
                                "description": "Name of an existing table, see list-tables"
                            },
                            "key": {
                                "type": "string",
                                "description": "Exact key of the record: letters, digits, _ and -, e.g. project-x; generated from the current time if missing"
                            },
                            "fields": {
                                "type": "object",
                                "additionalProperties": { "type": "string" },
                                "description": "Declared fields with their new values, e.g. {\\"status\\": \\"done\\"}"
                            },
                            "append": {
                                "type": "object",
                                "additionalProperties": { "type": "string" },
                                "description": "Declared fields with a text to add on a new line below the stored value, e.g. for a log"
                            }
                        },
                        "required": ["table"],
                        "additionalProperties": false
                    }
                    """);

    @Override
    @Requirement({R3_1, R3_2, R3_3, R3_4, R3_5, R3_6, R3_7, R3_8, R3_9, R3_10, R3_11, R3_12, R3_13, R3_14, R3_15,
            R3_16, R3_17, R3_18, R3_19, R3_20, R6_1, R6_2, R6_3})
    public Map<String, String> apply(Map<String, Object> arguments) {
        return Answer.toChange(json -> record(json, Input.of(arguments)));
    }

    static JSONWriter record(JSONWriter json, Input input) throws IOException {
        var stored = Records.store(input.text("table"), input.text("key"), input.fields("fields"), input.fields("append"),
                input.flaws());
        return json.object()
                .key("table").value(stored.table())
                .key("key").value(stored.key())
                .key("outcome").value(Answer.outcome(stored.outcome()))
                .endObject();
    }
}
