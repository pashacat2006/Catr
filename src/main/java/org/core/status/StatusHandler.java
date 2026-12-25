package org.core.status;

import org.core.config.ServerConfig;
import org.core.network.PacketIO;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class StatusHandler {
    private final String template;
    private final int max;
    private final java.util.concurrent.atomic.AtomicInteger online = new java.util.concurrent.atomic.AtomicInteger();

    public int occupiedSlots() {
        return online.get();
    }

    public boolean enter() {
        return online.getAndUpdate(n -> Math.min(max, n + 1)) < max;
    }

    public void leave() {
        online.decrementAndGet();
    }

    public StatusHandler(ServerConfig config) throws IOException {
        Path icon = config.getFolder().resolve("server_icon.png");
        String base64Icon = encodeImage(icon);

        String json = "{\"version\":{\"name\":\"1.21.11\",\"protocol\":774},\"players\":{\"max\":"
                + config.getMaxPlayers() + ",\"online\":0},\"description\":{\"text\":\""
                + config.getDescription() + "\"}}";

        if (!base64Icon.isEmpty()) {
            json = json.substring(0, json.length() - 1)
                    + ",\"favicon\":\"data:image/png;base64,"
                    + base64Icon + "\"}";
        }

        template = json;
        max = config.getMaxPlayers();
    }

    private String encodeImage(Path image) throws IOException {
        if (Files.isRegularFile(image)) {
            byte[] imageBytes = Files.readAllBytes(image);
            return Base64.getEncoder().encodeToString(imageBytes);
        }
        return "";
    }

    public void handle(InputStream input, OutputStream output) throws IOException {
        int requestLength = input.read();
        int requestId = input.read();
        if (requestLength != 1 || requestId != 0) {
            return;
        }

        byte[] data = template.replace("\"online\":0", "\"online\":" + online.get()).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        PacketIO.writeVarInt(body, 0);
        PacketIO.writeVarInt(body, data.length);
        body.write(data);
        PacketIO.writePacket(output, body);

        byte[] ping = input.readNBytes(10);
        if (ping.length == 10 && ping[0] == 9 && ping[1] == 1) {
            output.write(ping);
            output.flush();
        }
    }
}
