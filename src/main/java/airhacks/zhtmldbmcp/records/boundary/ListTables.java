package airhacks.zhtmldbmcp.records.boundary;

import static airhacks.zhtmldbmcp.records.Requirement.Rn.*;

import airhacks.zhtmldbmcp.records.Requirement;
import airhacks.zhtmldbmcp.records.control.Tables;
import java.io.IOException;
import java.util.Map;
import java.util.function.Function;
import org.json.JSONWriter;

public class ListTables implements Function<Map<String, Object>, Map<String, String>> {

    public static final Map<String, String> TOOL_SPEC = Map.of(
            "name", "list-tables",
            "description", """
                    Lists all tables of the persistent datastore with their fields and number of records. \
                    Call it first, before you store or look up anything, and reuse an existing table \
                    whenever its fields fit.""",
            "inputSchema", """
                    {
                        "type": "object",
                        "properties": {},
                        "additionalProperties": false
                    }
                    """);

    @Override
    @Requirement({R1_1, R1_2, R1_3})
    public Map<String, String> apply(Map<String, Object> arguments) {
        return Answer.toReading(ListTables::tables);
    }

    static JSONWriter tables(JSONWriter json) throws IOException {
        var tables = Tables.list();
        json.object();
        if (tables.isEmpty()) {
            json.key("message").value("the datastore is empty, no table exists");
        }
        json.key("tables").array();
        tables.forEach(listed -> table(json, listed));
        return json.endArray().endObject();
    }

    static void table(JSONWriter json, Tables.Listed listed) {
        json.object().key("table").value(listed.table().name());
        Answer.texts(json, "fields", listed.table().fields());
        json.key("records").value(listed.records()).endObject();
    }
}
