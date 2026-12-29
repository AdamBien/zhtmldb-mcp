package airhacks.zmcp.configuration.control;

import java.nio.file.Path;
import java.util.Optional;

public interface Configuration {

    /// file receiving the complete log, including requests and responses; not set by default
    static Optional<Path> logFile() {
        return Optional.of(ZCfg.string("log.file", ""))
                .filter(file -> !file.isBlank())
                .map(Path::of);
    }

    /// directory with the prompts, used when none is passed as argument
    static Path promptsDirectory() {
        return Path.of(ZCfg.string("prompts.dir", "./prompts"));
    }

    /// port of the HTTP transport
    static int httpPort() {
        return Integer.parseInt(ZCfg.string("http.port", "7070"));
    }
}
