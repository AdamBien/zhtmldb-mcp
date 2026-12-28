package airhacks.zhtmldbmcp.records.control;

import java.util.ArrayList;
import java.util.List;

/// Collects everything wrong with one request, so the rejection names all of it at once.
public class Flaws {

    List<String> found = new ArrayList<>();

    public void add(String flaw) {
        this.found.add(flaw);
    }

    void reject() {
        if (!this.found.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", this.found));
        }
    }
}
