package airhacks.zmcp.log.control;

import airhacks.zmcp.Origin;
import airhacks.zmcp.configuration.control.Configuration;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Origin(url = "https://github.com/AdamBien/zcl", version = "7d72b3e")
public enum Log {

    ERROR(Color.RED),
    USER(Color.CYAN),
    INFO(Color.GREEN),
    DEBUG(Color.VIOLET),
    REQUEST(Color.BLUE),
    RESPONSE(Color.MAGENTA),
    HTTP(Color.BLUE);

    enum Color {
        RED("\u001B[38;2;220;50;47m"),          // Solarized Red #dc322f
        MAGENTA("\u001B[38;2;211;54;130m"),     // Solarized Magenta #d33682
        VIOLET("\u001B[38;2;108;113;196m"),     // Solarized Violet #6c71c4
        BLUE("\u001B[38;2;38;139;210m"),        // Solarized Blue #268bd2
        CYAN("\u001B[38;2;42;161;152m"),        // Solarized Cyan #2aa198
        GREEN("\u001B[38;2;133;153;0m");        // Solarized Green #859900

        String code;

        Color(String code) {
            this.code = code;
        }
    }

    static final String RESET = "\u001B[0m";

    String value;

    Log(Color color) {
        this.value = color.code + "%s" + RESET;
    }

    String formatted(String raw) {
        return this.value.formatted(raw);
    }

    void out(String message) {
        Configuration.logFile().ifPresent(file -> append(file, formatted(message)));
    }

    static void append(Path file, String message) {
        try {
            Files.writeString(file, message + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Cannot write log file: " + e);
        }
    }

    public static void error(String message) {
        if (Configuration.logFile().isEmpty()) {
            System.err.println(ERROR.formatted(message));
        }
        ERROR.out(message);
    }

    public static void info(String message) {
        INFO.out(message);
    }

    public static void debug(String message) {
        DEBUG.out(message);
    }

    public static void request(String message) {
        REQUEST.out(message);
    }

    public static void response(String message) {
        RESPONSE.out(message);
    }

    /// Shows a request on stdout, which is free only with the HTTP transport.
    public static void http(String message) {
        IO.println(HTTP.formatted(message));
    }

    /// Answers the user on stdout, so it must not be used once the stdio protocol has started.
    public static void user(String message) {
        IO.println(USER.formatted(message));
    }

    public static void stop(String message) {
        error(message);
        System.exit(1);
    }
}
