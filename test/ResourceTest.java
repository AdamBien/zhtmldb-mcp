import airhacks.zmcp.configuration.control.ZCfg;
import airhacks.zmcp.resources.control.FileAccess;
import airhacks.zmcp.resources.entity.Resource;

void main() throws IOException {
    ZCfg.load("zmcp-test");
    toJson();

    var directory = TemporaryFiles.directory();
    listed(directory, "Example.java", "Example.java", "text/plain");
    listed(directory, "readme.txt", "readme.txt", "text/plain");
    listed(directory, "index.html", "index.html", "text/html");
    listed(directory, "config.xml", "config.xml", "text/xml", "application/xml");
    listed(directory, "data.json", "data.json", "application/json");
    listed(directory, "data.xyz", "data.xyz", null, "text/plain", "chemical/x-xyz");
    listed(directory, "my document.txt", "my%20document.txt", "text/plain");
    listed(directory, "test@file#1.txt", "test@file%231.txt", "text/plain");
}

void toJson() {
    var resource = new Resource("postgres://database/customers/schema", "customers", "Customer Database Schema", "application/sql");
    JSONAssertions.assertEquals(resource.toJson(), """
            {
                "uri": "postgres://database/customers/schema",
                "name": "customers",
                "title": "Customer Database Schema",
                "mimeType": "application/sql"
            }""");
}

void listed(Path directory, String name, String encodedName, String... mimeTypes) throws IOException {
    TemporaryFiles.file(directory.resolve(name), "content");
    var resource = FileAccess.of(directory).listResources().stream()
            .filter(candidate -> name.equals(candidate.name()))
            .findFirst()
            .orElseThrow(() -> new AssertionError(name + " is not listed"));
    assert resource.uri().startsWith("file:") : name + ": unexpected uri " + resource.uri();
    assert resource.uri().endsWith("/" + encodedName) : name + ": unexpected uri " + resource.uri();
    assert name.equals(resource.title()) : name + ": unexpected title " + resource.title();
    assert Arrays.asList(mimeTypes).contains(resource.mimeType()) : name + ": unexpected mime type " + resource.mimeType();
}
