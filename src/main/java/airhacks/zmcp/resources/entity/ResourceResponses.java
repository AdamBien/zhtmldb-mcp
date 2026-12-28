package airhacks.zmcp.resources.entity;

import org.json.JSONArray;
import org.json.JSONObject;

import airhacks.zmcp.jsonrpc.entity.JsonRPCResponses;

public interface ResourceResponses {

    static JSONObject listResources(Object id, String resourcesJson) {
        var response = JsonRPCResponses.response(id);
        var result = new JSONObject();
        result.put("resources", new JSONArray(resourcesJson));
        response.put("result", result);
        return response;
    }

    /**
     * https://modelcontextprotocol.io/specification/2025-03-26/server/resources#reading-resources
     * 
     * @param id
     * @param uri
     * @param mimeType
     * @param content
     * @return
     */
    static JSONObject readResource(Object id, String uri, FileResourceContent resource) {
        var response = JsonRPCResponses.response(id);
        var result = new JSONObject();
        var contents = new JSONArray();
        
        var content = new JSONObject();
        content.put("uri", uri);
        content.put("mimeType", resource.mimeType());
        
        var contentKey = resource.isBlob() ? "blob" : "text";
        var encodedContent = resource.encodedContent();
        
        if (resource.isBlob()) {
            content.put(contentKey, encodedContent);
        } else {
            // For text content, encodedContent is already a quoted JSON string
            // We need to parse it to get the actual string value
            var jsonString = """
                    {"temp": %s}
                    """.formatted(encodedContent);
            var temp = new JSONObject(jsonString);
            content.put(contentKey, temp.getString("temp"));
        }
        
        contents.put(content);
        result.put("contents", contents);
        response.put("result", result);
        
        return response;
    }


}