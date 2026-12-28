package airhacks.zhtmldbmcp.records.control;

import java.util.List;

/// The names the datastore accepts for tables, fields and keys.
interface Names {

    String RESERVED = "index";

    static void check(String kind, String name, Flaws flaws) {
        if (!name.matches("[A-Za-z0-9_-]+")) {
            flaws.add("invalid %s '%s': only letters, digits, _ and - are allowed".formatted(kind, name));
        }
        if (name.startsWith("-")) {
            flaws.add("invalid %s '%s': it must not start with -".formatted(kind, name));
        }
        if (name.equals(RESERVED)) {
            flaws.add("invalid %s '%s': the name is reserved".formatted(kind, name));
        }
    }

    static String listed(List<String> names) {
        return names.isEmpty() ? "none" : String.join(", ", names);
    }
}
