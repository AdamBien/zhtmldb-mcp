import airhacks.zhtmldbmcp.configuration.control.ZCfg;
import airhacks.zhtmldbmcp.records.boundary.DefineTable;
import airhacks.zhtmldbmcp.records.boundary.FindRecords;
import airhacks.zhtmldbmcp.records.boundary.ListTables;
import airhacks.zhtmldbmcp.records.boundary.ReadRecord;
import airhacks.zhtmldbmcp.records.boundary.StoreRecord;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.json.JSONObject;

/// An agent working in a datastore of its own. The datastore folder does not exist at first.
record Agent(Path datastore) {

    record Answer(String content, boolean failed) {

        static Answer of(Map<String, String> result) {
            return new Answer(result.get("content"), Boolean.parseBoolean(result.get("error")));
        }

        JSONObject json() {
            assert !failed : "expected success but got: " + content;
            return new JSONObject(content);
        }

        /// The request failed, and the answer names everything given.
        void rejectedWith(String... named) {
            assert failed : "expected a rejection but got: " + content;
            var missing = Stream.of(named).filter(text -> !content.contains(text)).toList();
            assert missing.isEmpty() : "expected %s to be named in: %s".formatted(missing, content);
        }

        List<Object> fields() {
            return json().getJSONArray("fields").toList();
        }

        String outcome() {
            return json().getString("outcome");
        }

        String key() {
            return json().getString("key");
        }

        /// Matches as `table/key`, in the order returned.
        List<String> matches() {
            return named("records");
        }

        List<String> unreadable() {
            return json().has("unreadable") ? named("unreadable") : List.of();
        }

        List<String> named(String list) {
            var records = json().getJSONArray(list);
            return Stream.iterate(0, index -> index < records.length(), index -> index + 1)
                    .map(records::getJSONObject)
                    .map(record -> record.getString("table") + "/" + record.getString("key"))
                    .toList();
        }
    }

    static Agent start() throws IOException {
        var parent = Files.createTempDirectory("records-test");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> delete(parent)));
        return new Agent(parent.resolve("datastore")).choose();
    }

    static Agent withTodos() throws IOException {
        var agent = start();
        agent.define("todos", "title", "status", "log").json();
        return agent;
    }

    Agent choose() {
        System.setProperty("db.dir", this.datastore.toString());
        ZCfg.load("records-test");
        return this;
    }

    Answer list() {
        return Answer.of(new ListTables().apply(Map.of()));
    }

    Answer define(String table, String... fields) {
        return Answer.of(new DefineTable().apply(Map.of("table", table, "fields", List.of(fields))));
    }

    Answer store(Map<String, Object> request) {
        return Answer.of(new StoreRecord().apply(request));
    }

    Answer store(String key, Map<String, String> fields) {
        return store(Map.of("table", "todos", "key", key, "fields", fields));
    }

    Answer append(String key, String text) {
        return store(Map.of("table", "todos", "key", key, "append", Map.of("log", text)));
    }

    Answer find(Map<String, Object> request) {
        return Answer.of(new FindRecords().apply(request));
    }

    Answer read(String table, String key) {
        return Answer.of(new ReadRecord().apply(Map.of("table", table, "key", key)));
    }

    /// Stored fields of a record of the table todos.
    Map<String, Object> stored(String key) {
        return read("todos", key).json().getJSONObject("fields").toMap();
    }

    Path page(String table, String key) {
        return this.datastore.resolve(table).resolve(key + ".html");
    }

    /// Breaks a record as a manual edit does.
    void breakRecord(String table, String key) throws IOException {
        Files.writeString(page(table, key), Files.readString(page(table, key)).replace("</dl>", ""));
    }

    /// Breaks the page with the declared fields as a manual edit does.
    void breakTable(String table) throws IOException {
        var index = page(table, "index");
        Files.writeString(index, Files.readString(index).replace("</html>", ""));
    }

    /// Adds a field to a record without declaring it, as the data owner can.
    void storeUndeclared(String table, String key, String field, String value) throws IOException {
        var page = page(table, key);
        Files.writeString(page, Files.readString(page).replace("</dl>", "<dt>%s</dt><dd>%s</dd></dl>".formatted(field, value)));
    }

    static void delete(Path folder) {
        try (var files = Files.walk(folder)) {
            files.sorted(Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
