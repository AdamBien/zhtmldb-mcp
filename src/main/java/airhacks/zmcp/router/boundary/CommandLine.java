package airhacks.zmcp.router.boundary;

import airhacks.zmcp.configuration.control.Configuration;
import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.version.control.Version;
import java.nio.file.Path;
import java.util.ArrayList;

public interface CommandLine {

    static Args parse(String... arguments) {
        var directories = new ArrayList<Path>();
        var http = false;
        for (var argument : arguments) {
            switch (Arg.from(argument)) {
                case HTTP -> http = true;
                case HELP -> printUsage();
                case VERSION -> printVersion();
                case null -> directories.add(directory(argument));
            }
        }
        return Args.from(directories, http);
    }

    static Path directory(String argument) {
        if (argument.startsWith("-")) {
            Log.stop("Unknown option: " + argument);
        }
        return Path.of(argument);
    }

    static void printUsage() {
        Log.user("""
                Usage: zmcp [options] [resources] [prompts]

                  resources    Directory exposed to the client; without it, no files are exposed
                  prompts      Directory with the prompts (default: %s)

                Options:
                %s""".formatted(Configuration.promptsDirectory(), Arg.usage()));
        System.exit(0);
    }

    static void printVersion() {
        Log.user("zmcp " + Version.current());
        System.exit(0);
    }
}
