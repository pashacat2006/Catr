package org.core.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class ServerConfig {
    private final Path folder;
    private long seed = 774;
    private boolean resourcePack = true;
    private int port = 25565;
    private int maxPlayers = 10;
    private String ip = "127.0.0.1";
    private String description = "Catr";
    private String resource_pack_description = "Catr";
    private Path[] files = new Path[0];

    public ServerConfig(Path folder) {
        this.folder = folder;
    }

    public void load() throws IOException {
        addFile("server.properties", "port=25565\n"
                + "max_player=10\n"
                + "ip=127.0.0.1\n"
                + "seed=774\n"
                + "resource_pack=true\n"
                + "description=Example description by Catr\n"
                + "resource_pack_description=Catr");

        for (Path file : files) {
            String[] lines = Files.readString(file).split("\\R");
            readProperties(lines);
        }
    }

    public void addFile(String name, String content) throws IOException {
        Path file = folder.resolve(name);
        Files.createDirectories(file.getParent());

        if (Files.notExists(file) || Files.size(file) == 0) {
            Files.writeString(file, content);
        }

        for (Path registered : files) {
            if (registered.equals(file)) {
                return;
            }
        }
        files = Arrays.copyOf(files, files.length + 1);
        files[files.length - 1] = file;
    }

    private void readProperties(String[] lines) {
        for (String line : lines) {
            if (line.contains("=")) {
                String[] parts = line.split("=", 2);
                String key = parts[0].trim();
                String value = parts[1].trim();

                switch (key) {
                    case "seed" -> seed = Long.parseLong(value);
                    case "resource_pack" -> resourcePack = Boolean.parseBoolean(value);
                    case "port" -> port = Integer.parseInt(value);
                    case "max_player" -> maxPlayers = Math.clamp(Integer.parseInt(value), 1, 256);
                    case "ip" -> ip = value;
                    case "description" -> description = value;
                    case "resource_pack_description" -> resource_pack_description = value;
                }
            }
        }
    }

    public long getSeed() {
        return seed;
    }

    public boolean isResourcePackEnabled() {
        return resourcePack;
    }

    public Path getFolder() {
        return folder;
    }

    public int getPort() {
        return port;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public String getIp() {
        return ip;
    }

    public String getDescription() {
        return description;
    }

    public String getResourcePackDescription() {
        return resource_pack_description;
    }

    public String getResource_pack_description() {
        return getResourcePackDescription();
    }
}
