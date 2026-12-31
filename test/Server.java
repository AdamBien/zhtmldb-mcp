import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/// Runs the packaged application in its own process and home directory, so neither the settings
/// of the developer nor the exit of the application affect the test.
record Server(Path home, Path workingDirectory) {

    record Exit(int code, String out, String err) {}

    static final Path JAVA = Path.of(System.getProperty("java.home"), "bin", "java");

    static Server create() throws IOException {
        var home = TemporaryFiles.directory();
        return new Server(home, TemporaryFiles.directory(home.resolve("work")));
    }

    Exit run(List<String> systemProperties, String input, String... arguments) throws IOException, InterruptedException {
        var jar = Path.of(System.getProperty("java.class.path").split(File.pathSeparator)[0]).toAbsolutePath();
        var command = Stream.of(
                List.of(JAVA.toString(), "-Duser.home=" + this.home),
                systemProperties,
                List.of("-jar", jar.toString()),
                List.of(arguments))
                .flatMap(List::stream)
                .toList();
        var out = TemporaryFiles.registered(this.home.resolve("out"));
        var err = TemporaryFiles.registered(this.home.resolve("err"));
        var process = new ProcessBuilder(command)
                .directory(this.workingDirectory.toFile())
                .redirectOutput(out.toFile())
                .redirectError(err.toFile())
                .start();
        try (var stdin = process.outputWriter(StandardCharsets.UTF_8)) {
            stdin.write(input);
        } catch (IOException _) {
            // the application may exit without reading its input
        }
        var code = process.waitFor();
        return new Exit(code, java.nio.file.Files.readString(out), java.nio.file.Files.readString(err));
    }

    Exit run(String input, String... arguments) throws IOException, InterruptedException {
        return run(List.of(), input, arguments);
    }
}
