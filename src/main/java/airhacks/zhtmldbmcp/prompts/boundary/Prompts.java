package airhacks.zhtmldbmcp.prompts.boundary;

import static airhacks.zhtmldbmcp.prompts.Requirement.Rn.*;

import airhacks.zhtmldbmcp.prompts.Requirement;
import airhacks.zhtmldbmcp.prompts.control.Catalog;
import airhacks.zhtmldbmcp.prompts.control.Reason;
import airhacks.zhtmldbmcp.prompts.entity.Prompt;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public interface Prompts {

    record Picked(Prompt prompt, String request) {}

    @Requirement({R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7, R1_8, R1_9, R1_10, R1_11, R1_12, R2_1, R2_2, R2_3, R2_4,
            R2_5, R2_6, R2_7, R2_8, R2_9, R2_10, R2_11, R2_12, R3_9, R5_1, R5_2})
    static List<Prompt> listPrompts() {
        return catalog().offered();
    }

    /// An empty text counts as none. An `IllegalArgumentException` tells why the prompt cannot be picked.
    @Requirement({R3_1, R3_2, R3_3, R3_4, R3_5, R3_6, R3_7, R3_8, R3_9, R3_10, R3_11, R3_12, R3_13, R3_14, R4_1, R4_2,
            R4_3, R4_4, R4_5, R4_6, R4_7, R4_8, R4_9, R4_10, R4_11, R4_12, R5_1, R5_2})
    static Picked pickPrompt(String name, String text) {
        var prompt = catalog().named(name);
        return new Picked(prompt, prompt.request(text));
    }

    static Catalog catalog() {
        try {
            return Catalog.current();
        } catch (IOException unavailable) {
            throw new UncheckedIOException("the datastore cannot be read: " + Reason.of(unavailable), unavailable);
        }
    }
}
