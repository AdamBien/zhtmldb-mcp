package airhacks.zhtmldbmcp.records.boundary;

import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;

import airhacks.zhtmldbmcp.records.Requirement;
import airhacks.zhtmldbmcp.records.control.Records;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import org.json.JSONWriter;

public class ReadRecord implements Function<Map<String, Object>, Map<String, String>> {

    public static final Map<String, String> TOOL_SPEC = Map.of(
            "name", "read-record",
            "description", """
                    Returns one record with all its fields in full. The key has to match exactly; use \
                    find-records to look it up.""",
            "inputSchema", """
                    {
                        "type": "object",
                        "properties": {
                            "table": {
                                "type": "string",
                                "description": "Table of the record"
                            },
                            "key": {
                                "type": "string",
                                "description": "Exact key of the record"
                            }
                        },
                        "required": ["table", "key"],
                        "additionalProperties": false
                    }
                    """);

    @Override
    @Requirement({R5_1, R5_2, R5_3, R5_4, R5_5, R6_1, R6_2, R6_4})
    public Map<String, String> apply(Map<String, Object> arguments) {
        return Answer.toReading(json -> record(json, Input.of(arguments)));
    }

    static JSONWriter record(JSONWriter json, Input input) throws IOException {
        var record = Records.read(input.text("table"), input.text("key"), input.flaws());
        return Answer.record(json.object(), record, UnaryOperator.identity()).endObject();
    }
}
