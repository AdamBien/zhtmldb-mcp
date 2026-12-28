package airhacks.zhtmldbmcp.prompts.entity;

/// A ready-made request to an agent. The entered text follows the introduction; without a text, the
/// complete request is used instead.
public record Prompt(String name, String description, String optionalText, String introduction, String complete) {

    public String request(String text) {
        return text.isBlank() ? this.complete : paragraphs(this.introduction, text);
    }

    public static String paragraphs(String... paragraphs) {
        return String.join("\n\n", paragraphs);
    }
}
