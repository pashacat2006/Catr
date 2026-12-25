package org.core.pack;

import com.sun.net.httpserver.HttpServer;
import org.core.api.pack.ResourcePackBuilder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class ResourcePack implements org.core.api.pack.ResourcePack {
    private final byte[] zip;
    private final String sha1;
    private final UUID id;

    private ResourcePack(byte[] zip) {
        this.zip = zip;
        try {
            sha1 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(zip));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        id = UUID.nameUUIDFromBytes(sha1.getBytes(StandardCharsets.US_ASCII));
    }

    public static final class Builder implements ResourcePackBuilder {
        private final Map<String, byte[]> files = new TreeMap<>();
        private long size;
        private String description = "Catr";

        @Override
        public Builder description(String description) {
            this.description = Objects.requireNonNull(description);
            return this;
        }

        private static String escape(String value) {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                if (c == '"' || c == '\\') result.append('\\');
                if (c < 32) result.append("\\u%04x".formatted((int) c));
                else result.append(c);
            }
            return result.toString();
        }

        @Override
        public Builder asset(String namespace, String path, byte[] content) {
            if (!namespace.matches("[a-z0-9_-][a-z0-9_.-]*") || !path.matches("[a-z0-9_./-]+")) {
                throw new IllegalArgumentException("Invalid resource name");
            }
            for (String part : path.split("/", -1)) {
                if (part.isEmpty() || part.equals("..") || part.equals(".")) {
                    throw new IllegalArgumentException("Invalid resource path");
                }
            }
            String key = "assets/" + namespace + "/" + path;
            if (files.containsKey(key) || files.size() >= 4096 || size + content.length > 64L << 20) {
                throw new IllegalArgumentException("Duplicate or oversized resource: " + key);
            }
            files.put(key, content.clone());
            size += content.length;
            return this;
        }

        @Override
        public Builder text(String namespace, String path, String content) {
            return asset(namespace, path, content.getBytes(StandardCharsets.UTF_8));
        }

        @Override
        public ResourcePack build() throws IOException {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
                String meta = """
                        {"pack":{"description":"%s","min_format":[75,0],"max_format":[75,0]}}
                        """.formatted(escape(description));
                writeEntry(zip, "pack.mcmeta", meta.getBytes(StandardCharsets.UTF_8));
                for (var file : files.entrySet()) writeEntry(zip, file.getKey(), file.getValue());
            }
            return new ResourcePack(bytes.toByteArray());
        }

        private void writeEntry(ZipOutputStream zip, String key, byte[] data) throws IOException {
            ZipEntry entry = new ZipEntry(key);
            entry.setTimeLocal(LocalDateTime.of(2001, 1, 1, 0, 0));
            zip.putNextEntry(entry);
            zip.write(data);
            zip.closeEntry();
        }
    }

    @Override
    public void save(Path file) throws IOException {
        Files.write(file, zip);
    }

    @Override
    public UUID id() {
        return id;
    }

    @Override
    public String sha1() {
        return sha1;
    }

    @Override
    public int size() {
        return zip.length;
    }

    public final class Host implements org.core.api.pack.ResourcePack.Host {
        private final HttpServer server;
        private final Offer offer;

        private Host() throws IOException {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 32);
            String path = "/" + sha1 + ".zip";
            offer = new Offer(id, "http://127.0.0.1:" + server.getAddress().getPort() + path, sha1);
            server.createContext(path, exchange -> {
                try (exchange) {
                    if (!path.equals(exchange.getRequestURI().getRawPath())) {
                        exchange.sendResponseHeaders(404, -1);
                    } else if (!exchange.getRequestMethod().equals("GET")) {
                        exchange.sendResponseHeaders(405, -1);
                    } else {
                        exchange.getResponseHeaders().set("Content-Type", "application/zip");
                        exchange.sendResponseHeaders(200, zip.length);
                        exchange.getResponseBody().write(zip);
                    }
                }
            });
            server.start();
        }

        @Override
        public Offer offer() {
            return offer;
        }

        @Override
        public void close() {
            server.stop(0);
        }
    }

    @Override
    public Host serveLocal() throws IOException {
        return new Host();
    }
}
