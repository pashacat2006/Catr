package org.core;

import org.core.api.CatrAPI;
import org.core.api.pack.ResourcePack;
import org.core.config.ServerConfig;
import org.core.network.MinecraftServer;
import org.core.status.StatusHandler;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;

public class Main {
    public static ServerConfig config;

    public static CatrAPI createAPI(ServerConfig settings) throws IOException {
        var server = new MinecraftServer(settings, new StatusHandler(settings));
        return new CatrAPI(server, org.core.pack.ResourcePack.Builder::new);
    }

    public static void main(String[] args) {
        try {
            Path jar = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            config = new ServerConfig(jar.getParent());
            config.load();

            CatrAPI api = createAPI(config);
            if (api.server().settings().resourcePackEnabled()) {
                api.server().start(defaultPack(api));
            } else {
                api.server().start();
            }
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private static ResourcePack defaultPack(CatrAPI api) throws IOException {
        return api.resourcePack()
                .text("minecraft", "lang/ru_ru.json", """
                        {"block.minecraft.grass_block":"Дёрн Catr"}
                        """)
                .text("minecraft", "lang/en_us.json", """
                        {"block.minecraft.grass_block":"Catr Grass Block"}
                        """)
                .build();
    }
}
