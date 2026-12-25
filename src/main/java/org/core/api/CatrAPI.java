package org.core.api;

import org.core.api.pack.ResourcePackBuilder;
import org.core.api.server.CatrServer;
import org.core.api.world.WorldView;

import java.util.Objects;
import java.util.function.Supplier;

public final class CatrAPI {
    private final CatrServer server;
    private final Supplier<ResourcePackBuilder> builders;

    public CatrAPI(CatrServer server, Supplier<ResourcePackBuilder> builders) {
        this.server = Objects.requireNonNull(server);
        this.builders = Objects.requireNonNull(builders);
    }

    public CatrServer server() {
        return server;
    }

    public WorldView world() {
        return server.world();
    }

    public ResourcePackBuilder resourcePack() {
        return builders.get().description(server.settings().resourcePackDescription());
    }
}
