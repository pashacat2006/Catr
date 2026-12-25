package org.core.world;

import org.core.api.world.WorldView;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.concurrent.*;

public final class World implements AutoCloseable {
    public record Chunk(int x, int z) {}

    private final Terrain terrain;
    private final LinkedHashMap<Chunk, CompletableFuture<byte[]>> cache = new LinkedHashMap<>(512, .75f, true);
    private final ExecutorService workers;

    public World(long seed) {
        terrain = new Terrain(seed);
        int n = Math.clamp(Runtime.getRuntime().availableProcessors() - 1, 1, 6);
        workers = new ThreadPoolExecutor(n, n, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(512),
                Thread.ofPlatform().name("catr-terrain-", 0).factory(), new ThreadPoolExecutor.AbortPolicy());
    }

    public static WorldView view(long seed) {
        return new Terrain(seed);
    }

    public int spawnY() {
        return terrain.spawn().y();
    }

    public synchronized CompletableFuture<byte[]> chunk(Chunk key) throws IOException {
        var found = cache.get(key);
        if (found != null && !found.isCompletedExceptionally()) return found;
        try {
            var result = CompletableFuture.supplyAsync(() -> {
                try {
                    return new ChunkEncoder().encode(terrain, key.x, key.z);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }, workers);
            cache.put(key, result);
            if (cache.size() > 512) cache.pollFirstEntry();
            return result;
        } catch (RejectedExecutionException e) {
            throw new IOException("Terrain queue full", e);
        }
    }

    @Override
    public void close() {
        workers.shutdown();
    }
}
