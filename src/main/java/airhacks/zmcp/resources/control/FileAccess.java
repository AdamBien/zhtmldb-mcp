package airhacks.zmcp.resources.control;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import airhacks.zmcp.log.control.Log;
import airhacks.zmcp.resources.entity.FileResourceContent;
import airhacks.zmcp.resources.entity.Resource;

public record FileAccess(Path rootFolder) {

    static String UNKNOWN_MIME_TYPE = "application/octet-stream";

    public static FileAccess of(Path rootFolder) {
        return new FileAccess(rootFolder);
    }

    public List<Resource> listResources() {
        try (var files = Files.walk(rootFolder.toRealPath())) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(path -> existingFile(path).isPresent())
                    .map(FileAccess::resource)
                    .toList();
        } catch (IOException | UncheckedIOException e) {
            Log.error("Error listing resources: " + e);
            return List.of();
        }
    }

    static Resource resource(Path file) {
        try {
            return Resource.of(file, Files.probeContentType(file));
        } catch (IOException e) {
            Log.error("Error probing mime type: " + e);
            return Resource.of(file, "text/plain");
        }
    }

    /// Resolves symbolic links before comparing, so neither an absolute path, nor
    /// `..`, nor a link reaches a file outside the root folder.
    Optional<Path> existingFile(Path path) {
        try {
            var root = rootFolder.toRealPath();
            var file = root.resolve(path).toRealPath();
            return Optional.of(file)
                    .filter(candidate -> candidate.startsWith(root))
                    .filter(Files::isRegularFile);
        } catch (IOException e) {
            Log.info("File not accessible: " + e);
            return Optional.empty();
        }
    }

    public Optional<FileResourceContent> readFile(String uriString) {
        Log.info("Reading resource: " + uriString);
        var path = URI.create(uriString).getPath();
        if (path == null) {
            return Optional.empty();
        }
        return existingFile(Path.of(path)).flatMap(FileAccess::content);
    }

    static Optional<FileResourceContent> content(Path file) {
        try {
            var mimeType = Files.probeContentType(file);
            return Optional.of(new FileResourceContent(mimeType == null ? UNKNOWN_MIME_TYPE : mimeType, Files.readAllBytes(file)));
        } catch (IOException e) {
            Log.error("Error reading resource: " + e);
            return Optional.empty();
        }
    }
}
