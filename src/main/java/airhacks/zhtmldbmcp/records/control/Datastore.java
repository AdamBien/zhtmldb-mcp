package airhacks.zhtmldbmcp.records.control;

import airhacks.zhtmldbmcp.Origin;
import airhacks.zhtmldbmcp.configuration.control.Configuration;
import airhacks.zhtmldbmcp.records.entity.Record;
import airhacks.zhtmldbmcp.records.entity.Table;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

/// The folder the data owner has chosen: one folder per table, one page per record.
///
/// Tables and records are looked up in the listing of their folder and never resolved from a requested
/// name, so no name leads out of the datastore, and a name has to match exactly even where the file
/// system ignores case. Whatever a symbolic link inside leads out to is treated as not existing.
@Origin(url = "https://github.com/AdamBien/zhtmldb", version = "854d8f6")
interface Datastore {

    /// The same file zhtmldb locks, so changes of both queue up.
    String LOCK_FILE = ".zhtmldb.lock";

    /// File locks are held per process and do not queue its threads.
    Object PROCESS_LOCK = new Object();

    interface Change<T> {
        T apply() throws IOException;
    }

    /// Records of one table, with the keys of the unreadable ones.
    record Contents(Table table, List<Record> records, List<String> unreadable) {}

    static <T> T exclusively(Change<T> change) throws IOException {
        var folder = Files.createDirectories(Configuration.datastore());
        synchronized (PROCESS_LOCK) {
            try (var channel = FileChannel.open(folder.resolve(LOCK_FILE), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                    var _ = channel.lock()) {
                return change.apply();
            }
        }
    }

    static List<String> tableNames() throws IOException {
        var folder = Configuration.datastore();
        if (Files.notExists(folder)) {
            return List.of();
        }
        if (!Files.isDirectory(folder)) {
            throw new NotDirectoryException(folder.toString());
        }
        return names(folder, Datastore::isTable);
    }

    static boolean isTable(Path folder) {
        return isInside(folder.resolve(Page.INDEX));
    }

    static Optional<Table> table(String name) throws IOException {
        if (!tableNames().contains(name)) {
            return Optional.empty();
        }
        return Optional.of(new Table(name, Page.declaredFields(folder(name).resolve(Page.INDEX))));
    }

    static List<Table> tables() throws IOException {
        var tables = Stream.<Table>builder();
        for (var name : tableNames()) {
            table(name).ifPresent(tables);
        }
        return tables.build().toList();
    }

    static List<String> keys(Table table) throws IOException {
        return names(folder(table.name()), Datastore::isRecord).stream()
                .map(page -> page.substring(0, page.length() - Page.SUFFIX.length()))
                .sorted()
                .toList();
    }

    static boolean isRecord(Path page) {
        var name = page.getFileName().toString();
        return name.endsWith(Page.SUFFIX) && !name.equals(Page.INDEX) && isInside(page);
    }

    static Contents contents(Table table) throws IOException {
        var records = Stream.<Record>builder();
        var unreadable = Stream.<String>builder();
        for (var key : keys(table)) {
            record(table, key).ifPresentOrElse(records, () -> unreadable.add(key));
        }
        return new Contents(table, records.build().toList(), unreadable.build().toList());
    }

    /// Empty if the page of an existing record is unreadable.
    static Optional<Record> record(Table table, String key) {
        return Page.fields(page(table, key))
                .map(fields -> new Record(table.name(), key, fields).arranged(table.fields()));
    }

    static void save(Table table) throws IOException {
        var folder = folder(table.name());
        if (Files.exists(folder) && !tableNames().contains(table.name()) && !isEmptyFolder(folder)) {
            throw new FileAlreadyExistsException(folder.toString());
        }
        Files.createDirectories(folder);
        var tables = Stream.concat(tableNames().stream(), Stream.of(table.name())).distinct().sorted().toList();
        var pages = new LinkedHashMap<Path, String>();
        pages.put(Configuration.datastore().resolve(Page.INDEX), Page.ofDatastore(Configuration.name(), tables));
        pages.put(folder.resolve(Page.INDEX), index(table, labels(table)));
        write(pages);
    }

    static boolean isEmptyFolder(Path folder) throws IOException {
        return Files.isDirectory(folder) && names(folder, _ -> true).isEmpty();
    }

    static void save(Table table, Record changed) throws IOException {
        var page = page(table, changed.key());
        if (Files.exists(page) && !keys(table).contains(changed.key())) {
            throw new FileAlreadyExistsException(page.toString());
        }
        var labels = labels(table);
        labels.put(changed.key(), label(table, changed));
        var pages = new LinkedHashMap<Path, String>();
        pages.put(Configuration.datastore().resolve(Page.INDEX), Page.ofDatastore(Configuration.name(), tableNames()));
        pages.put(folder(table.name()).resolve(Page.INDEX), index(table, labels));
        pages.put(page, Page.ofRecord(table.name(), changed.key(), changed.arranged(table.fields()).fields()));
        write(pages);
    }

    static String index(Table table, SequencedMap<String, String> labels) {
        return Page.ofTable(Configuration.name(), table.name(), table.fields(), labels);
    }

    /// Labels by key; an unreadable record keeps its key, so it can be found and repaired.
    static SequencedMap<String, String> labels(Table table) throws IOException {
        var labels = new TreeMap<String, String>();
        for (var key : keys(table)) {
            labels.put(key, record(table, key).map(record -> label(table, record)).orElse(key));
        }
        return labels;
    }

    /// The first declared field says what a record is about, a generated key does not.
    static String label(Table table, Record record) {
        return table.fields().stream()
                .findFirst()
                .map(field -> record.fields().getOrDefault(field, ""))
                .filter(value -> !value.isBlank())
                .orElse(record.key());
    }

    /// Writes all pages to temporary files before it replaces the first one, so a full disk or a missing
    /// permission leaves the datastore as it was. The last page is the one requested: until it is
    /// replaced, nothing is stored.
    static void write(SequencedMap<Path, String> pages) throws IOException {
        var temporary = new LinkedHashMap<Path, Path>();
        try {
            for (var page : pages.entrySet()) {
                var file = Files.createTempFile(page.getKey().getParent(), ".zhtmldb", ".tmp");
                temporary.put(page.getKey(), file);
                file.toFile().setReadable(true, false);
                Files.writeString(file, page.getValue());
            }
            for (var page : temporary.entrySet()) {
                Files.move(page.getValue(), page.getKey(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            for (var file : temporary.values()) {
                Files.deleteIfExists(file);
            }
        }
    }

    static Path folder(String table) {
        return Configuration.datastore().resolve(table);
    }

    static Path page(Table table, String key) {
        return folder(table.name()).resolve(key + Page.SUFFIX);
    }

    static List<String> names(Path folder, Predicate<Path> wanted) throws IOException {
        try (var paths = Files.list(folder)) {
            return paths
                    .filter(wanted)
                    .map(path -> path.getFileName().toString())
                    .sorted()
                    .toList();
        }
    }

    static boolean isInside(Path path) {
        try {
            return path.toRealPath().startsWith(Configuration.datastore().toRealPath());
        } catch (IOException _) {
            return false;
        }
    }
}
