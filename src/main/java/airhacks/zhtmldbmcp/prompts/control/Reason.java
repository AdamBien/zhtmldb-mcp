package airhacks.zhtmldbmcp.prompts.control;

import airhacks.zhtmldbmcp.records.control.Tables;
import java.io.IOException;

public interface Reason {

    /// Includes the type, because the message of many file system exceptions is only the path.
    static String of(IOException unavailable) {
        return "%s: %s".formatted(unavailable.getClass().getSimpleName(), unavailable.getMessage());
    }

    static String of(Tables.Unreadable table) {
        return "the declared fields of the table '%s' are unreadable: %s".formatted(table.name(), of(table.cause()));
    }
}
