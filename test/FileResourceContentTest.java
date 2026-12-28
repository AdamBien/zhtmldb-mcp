import airhacks.zmcp.resources.entity.FileResourceContent;

void main() {
    verify("text/plain", false, "\"Hello, world!\"");
    verify("app/binary", true, "SGVsbG8sIHdvcmxkIQ==");
}

void verify(String mimeType, boolean blob, String encoded) {
    var content = new FileResourceContent(mimeType, "Hello, world!".getBytes());
    assert content.isBlob() == blob : "%s: expected blob %s".formatted(mimeType, blob);
    assert encoded.equals(content.encodedContent())
            : "%s: expected %s but got %s".formatted(mimeType, encoded, content.encodedContent());
}
