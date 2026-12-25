package org.core.api.server;

import org.core.api.pack.ResourcePack;
import org.core.api.world.WorldView;

import java.io.IOException;

public interface CatrServer {
    ServerSettings settings();
    WorldView world();
    int occupiedSlots();

    default void start() throws IOException {
        start(null);
    }

    void start(ResourcePack pack) throws IOException;
}
