package org.core.api.server;

public record ServerSettings(
        String ip,
        int port,
        int maxPlayers,
        String description,
        boolean resourcePackEnabled,
        String resourcePackDescription
) {}
