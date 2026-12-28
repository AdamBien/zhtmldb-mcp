import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/// Files are deleted on exit in reverse order of their creation, so directories are empty by then.
interface TemporaryFiles {

    static Path directory() throws IOException {
        return registered(Files.createTempDirectory("zmcp-test"));
    }

    static Path directory(Path directory) throws IOException {
        return registered(Files.createDirectory(directory));
    }

    static Path file(Path file, String content) throws IOException {
        return registered(Files.writeString(file, content));
    }

    static Path link(Path link, Path target) throws IOException {
        return registered(Files.createSymbolicLink(link, target));
    }

    static Path registered(Path path) {
        path.toFile().deleteOnExit();
        return path;
    }
}
