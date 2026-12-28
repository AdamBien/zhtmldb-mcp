package airhacks.zmcp.resources.entity;

import java.util.Base64;
import java.util.List;
import org.json.JSONObject;

public record FileResourceContent(String mimeType, byte[] content) {

    static final List<String> TEXT_MIME_TYPES = List.of("text/plain", "text/markdown", "text/html", "text/css",
            "text/javascript", "application/json", "application/xml");

    public boolean isBlob() {
        return !TEXT_MIME_TYPES.contains(this.mimeType.toLowerCase());
    }

    public String encodedContent() {
        if (!this.isBlob()) {
            var stringified = new String(this.content);
            return JSONObject.quote(stringified);
        }
        return Base64
                .getEncoder()
                .encodeToString(this.content);
    }
}
