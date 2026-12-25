package org.core.network;

import org.core.config.ServerConfig;
import org.core.api.pack.ResourcePack;
import org.core.api.server.CatrServer;
import org.core.api.server.ServerSettings;
import org.core.api.world.WorldView;
import org.core.status.StatusHandler;
import org.core.world.World;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class MinecraftServer implements CatrServer {
    private final WorldView view;
    private final ServerConfig config;
    private final StatusHandler statusHandler;

    public MinecraftServer(ServerConfig config, StatusHandler statusHandler) {
        this.config = config;
        this.view = World.view(config.getSeed());
        this.statusHandler = statusHandler;
    }

    @Override
    public ServerSettings settings() {
        return new ServerSettings(config.getIp(), config.getPort(), config.getMaxPlayers(),
                config.getDescription(), config.isResourcePackEnabled(), config.getResourcePackDescription());
    }

    @Override
    public int occupiedSlots() {
        return statusHandler.occupiedSlots();
    }

    @Override
    public WorldView world() {
        return view;
    }

    @Override
    public void start(ResourcePack pack) throws IOException {
        InetAddress address = InetAddress.getByName(config.getIp());
        Semaphore connections = new Semaphore(config.getMaxPlayers() + 32);
        try (ServerSocket server = new ServerSocket(config.getPort(), 50, address);
             World world = new World(view.seed());
             ResourcePack.Host host = pack != null && config.isResourcePackEnabled() ? pack.serveLocal() : null;
             var sessions = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println("Catr listening on " + server.getLocalSocketAddress());
            while (true) {
                Socket client = server.accept();
                if (!connections.tryAcquire()) {
                    client.close();
                    continue;
                }
                sessions.execute(() -> {
                    try (client) {
                        client.setTcpNoDelay(true);
                        var offer = host != null && client.getInetAddress().isLoopbackAddress() ? host.offer() : null;
                        new ClientSession(client, statusHandler, world, config, offer).handle();
                    } catch (IOException | RuntimeException e) {
                        System.out.println("Catr session: " + e);
                    } finally {
                        connections.release();
                    }
                });
            }
        }
    }
}
