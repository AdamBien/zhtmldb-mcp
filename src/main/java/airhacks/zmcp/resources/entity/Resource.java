package airhacks.zmcp.resources.entity;

import java.nio.file.Path;

import org.json.JSONObject;

/**
 * represents a resource according to: https://modelcontextprotocol.io/docs/concepts/resources#resource-discovery
 */
public record Resource(
        String uri,
        String name,
        String title,
        String mimeType) {


    public static Resource of(Path file, String mimeType) {
        var name = file.getFileName().toString();
        return new Resource(file.toUri().toString(), name, name, mimeType);
    }

    public JSONObject toJson() {
        var json = new JSONObject();
        json.put("uri", uri());
        json.put("name", name());
        json.put("title", title());
        json.put("mimeType", mimeType());
        return json;
    }
}