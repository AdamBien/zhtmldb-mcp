package airhacks.zmcp.router.boundary;

import airhacks.zmcp.configuration.control.Configuration;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public record Args(Optional<Path> resourceDir, Path promptsDir) {

    static Args from(List<Path> directories) {
        return new Args(
                directories.stream().findFirst(),
                directories.stream().skip(1).findFirst().orElseGet(Configuration::promptsDirectory));
    }
}
