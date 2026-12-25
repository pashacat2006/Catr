package org.core.api.pack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public interface ResourcePackBuilder {
    ResourcePackBuilder description(String description);
    ResourcePackBuilder asset(String namespace, String path, byte[] content);

    default ResourcePackBuilder text(String namespace, String path, String content) {
        return asset(namespace, path, content.getBytes(StandardCharsets.UTF_8));
    }

    default ResourcePackBuilder file(String namespace, String path, Path source) throws IOException {
        return asset(namespace, path, Files.readAllBytes(source));
    }

    ResourcePack build() throws IOException;
}
