package airhacks.zmcp.router.boundary;

import java.util.stream.Collectors;
import java.util.stream.Stream;

enum Arg {
    HTTP("-http", "Answer over HTTP on the port http.port instead of stdin and stdout"),
    HELP("-help", "Show this help"),
    VERSION("-version", "Show version");

    String option;
    String description;

    Arg(String option, String description) {
        this.option = option;
        this.description = description;
    }

    boolean matches(String value) {
        return this.option.equals(value);
    }

    static Arg from(String value) {
        return Stream.of(values())
                .filter(arg -> arg.matches(value))
                .findFirst()
                .orElse(null);
    }

    static String usage() {
        return Stream.of(values())
                .map(arg -> "  %-12s %s".formatted(arg.option, arg.description))
                .collect(Collectors.joining("\n"));
    }
}
