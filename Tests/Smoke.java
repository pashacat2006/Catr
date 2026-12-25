import org.core.config.ServerConfig;
import org.core.network.ClientSession;
import org.core.network.PacketIO;
import org.core.pack.ResourcePack;
import org.core.status.StatusHandler;
import org.core.world.World;

import java.io.*;
import java.net.*;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.ZipInputStream;

class Smoke {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    static void send(Socket s, int... bytes) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        for (int n : bytes) b.write(n);
        PacketIO.writePacket(s.getOutputStream(), b);
    }

    static DataInputStream read(Socket s, int id) throws IOException {
        var p = new DataInputStream(new ByteArrayInputStream(PacketIO.readPacket(s.getInputStream(), 200000)));
        check(p.readUnsignedByte() == id);
        return p;
    }

    static int v(DataInputStream p) throws IOException {
        int value = 0;
        for (int i = 0; i <= 28; i += 7) {
            int b = p.readUnsignedByte();
            value |= (b & 127) << i;
            if (b < 128) return value;
        }
        throw new IOException();
    }

    static String string(DataInputStream p) throws IOException {
        return new String(p.readNBytes(v(p)), java.nio.charset.StandardCharsets.UTF_8);
    }

    static void login(Socket s, int player) throws IOException {
        s.setSoTimeout(10000);
        send(s, 0, 134, 6, 1, 'x', 99, 221, 2);
        send(s, 0, 1, player, 0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,player);
        read(s, 2);
        send(s, 3);
        read(s, 12);
        var packs = read(s, 14);
        check(v(packs) == 1 && string(packs).equals("minecraft") && string(packs).equals("core")
                && string(packs).equals("1.21.11"));
        send(s, 7, 1, 9,'m','i','n','e','c','r','a','f','t',4,'c','o','r','e',7,'1','.','2','1','.','1','1');
        for (int i = 0; i < 23; i++) read(s, 7);
        var tags = read(s, 13);
        check(v(tags) == 14);
        read(s, 3);
        send(s, 3);
        for (int id : new int[]{48, 95, 38, 70}) read(s, id);
        send(s, 0, 1);
        read(s, 92);
    }

    static void batch(Socket s, Set<World.Chunk> view, World world) throws Exception {
        read(s, 12);
        for (int i = 0; i < 9; i++) {
            var data = read(s, 44);
            var key = new World.Chunk(data.readInt(), data.readInt());
            check(view.add(key));
            check(Arrays.equals(data.readAllBytes(), world.chunk(key).get()));
        }
        check(v(read(s, 11)) == 9);
        send(s, 10, 65, 0, 0, 0);
    }

    static void pack(Socket s) throws Exception {
        var p = read(s, 79);
        byte[] id = p.readNBytes(16);
        URI uri = URI.create(string(p));
        check(uri.getHost().equals("127.0.0.1"));
        String hash = string(p);
        check(!p.readBoolean() && !p.readBoolean());
        byte[] bytes;
        try (var in = uri.toURL().openStream()) {
            bytes = in.readAllBytes();
        }
        check(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes)).equals(hash));
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            check(zip.getNextEntry().getName().equals("pack.mcmeta"));
            check(zip.getNextEntry().getName().equals("assets/catr/lang/en_us.json"));
        }
        var reply = new ByteArrayOutputStream();
        reply.write(48);
        reply.write(id);
        reply.write(1);
        PacketIO.writePacket(s.getOutputStream(), reply);
    }

    public static void main(String[] args) throws Exception {
        var config = new ServerConfig(Path.of("build"));
        var status = new StatusHandler(config);
        var pack = new ResourcePack.Builder().text("catr", "lang/en_us.json", "{}").build();
        InetAddress local = InetAddress.getByName("127.0.0.1");
        try (var world = new World(774);
             var host = pack.serveLocal();
             var pool = Executors.newVirtualThreadPerTaskExecutor();
             var server = new ServerSocket(0, 10, local)) {
            List<Future<?>> tasks = new ArrayList<>();
            try (var a = new Socket(local, server.getLocalPort());
                 var b = new Socket(local, server.getLocalPort())) {
                for (int i = 0; i < 2; i++) {
                    Socket peer = server.accept();
                    tasks.add(pool.submit(() -> {
                        try (peer) {
                            new ClientSession(peer, status, world, config, host.offer()).handle();
                        }
                        return null;
                    }));
                }
                login(a, 'A');
                login(b, 'B');
                Set<World.Chunk> view = new HashSet<>();
                batch(a, view, world);
                pack(a);
                batch(b, new HashSet<>(), world);
                pack(b);
                for (int i = 1; i < 9; i++) batch(a, view, world);
                check(view.size() == 81);
                var move = new ByteArrayOutputStream();
                var data = new DataOutputStream(move);
                data.writeByte(29);
                data.writeDouble(-0.5);
                data.writeDouble(71);
                data.writeDouble(0);
                data.writeByte(1);
                PacketIO.writePacket(a.getOutputStream(), move);
                check(v(read(a, 92)) == -1);
                for (int i = 0; i < 9; i++) {
                    var packet = read(a, 37);
                    int z = packet.readInt(), x = packet.readInt();
                    check(x == 4 && view.remove(new World.Chunk(x, z)));
                }
                batch(a, view, world);
                check(view.size() == 81 && view.contains(new World.Chunk(-5, 0)));
                for (int i = 1; i < 9; i++) batch(b, new HashSet<>(), world);
            }
            for (var task : tasks) task.get(10, TimeUnit.SECONDS);
            var origin = new World.Chunk(0, 0);
            check(world.chunk(origin) == world.chunk(origin));
            try (var repeat = new World(774); var different = new World(42)) {
                check(Arrays.equals(world.chunk(origin).get(), repeat.chunk(origin).get()));
                check(!Arrays.equals(world.chunk(origin).get(), different.chunk(origin).get()));
            }
        }
        System.out.println("Catr smoke OK");
    }
}
