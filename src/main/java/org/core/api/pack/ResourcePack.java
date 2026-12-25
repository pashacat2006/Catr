package org.core.api.pack;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

public interface ResourcePack {
    UUID id();
    String sha1();
    int size();
    void save(Path file) throws IOException;
    Host serveLocal() throws IOException;

    record Offer(UUID id, String url, String sha1) {}

    interface Host extends AutoCloseable {
        Offer offer();

        @Override
        void close();
    }
}
