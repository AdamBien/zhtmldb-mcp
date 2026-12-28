package airhacks.zhtmldbmcp.records.boundary;

import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;

import airhacks.zhtmldbmcp.records.Requirement;
import airhacks.zhtmldbmcp.records.control.Tables;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import org.json.JSONWriter;

public class DefineTable implements Function<Map<String, Object>, Map<String, String>> {

    public static final Map<String, String> TOOL_SPEC = Map.of(
            "name", "define-table",
            "description", """
                    Creates a table with its fields, or adds fields to an existing table. Define a table \
                    only if list-tables shows none that fits. Existing fields are never removed. \
                    Choose names that explain themselves, because other agents see nothing else, and \
                    put the field that says what a record is about first.""",
            "inputSchema", """
                    {
                        "type": "object",
                        "properties": {
                            "table": {
                                "type": "string",
                                "description": "Name of the table: letters, digits, _ and -, e.g. todos"
                            },
                            "fields": {
                                "type": "array",
                                "items": { "type": "string" },
                                "minItems": 1,
                                "description": "Names of the fields: letters, digits, _ and -, e.g. title, status, notes"
                            }
                        },
                        "required": ["table", "fields"],
                        "additionalProperties": false
                    }
                    """);

    @Override
    @Requirement({R2_1, R2_2, R2_3, R2_4, R2_5, R2_6, R2_7, R2_8, R2_9, R2_10, R6_1, R6_2, R6_3})
    public Map<String, String> apply(Map<String, Object> arguments) {
        return Answer.toChange(json -> table(json, Input.of(arguments)));
    }

    static JSONWriter table(JSONWriter json, Input input) throws IOException {
        var defined = Tables.define(input.text("table"), input.texts("fields"), input.flaws());
        json.object().key("table").value(defined.table().name());
        Answer.texts(json, "fields", defined.table().fields());
        return json.key("outcome").value(Answer.outcome(defined.outcome())).endObject();
    }
}
