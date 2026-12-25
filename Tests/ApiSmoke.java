import org.core.Main;
import org.core.api.CatrAPI;
import org.core.api.pack.ResourcePack;
import org.core.api.world.SpawnPoint;
import org.core.config.ServerConfig;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.ZipFile;

class ApiSmoke {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("catr-api-");
        Path properties = folder.resolve("server.properties");
        Path asset = folder.resolve("message.txt");
        Path zip = folder.resolve("pack.zip");
        try {
            Files.writeString(properties, "seed=987\nmax_player=3\nresource_pack_description=Мир \"Catr\" \\ 100%\n");
            Files.writeString(asset, "Привет");
            ServerConfig config = new ServerConfig(folder);
            config.load();
            CatrAPI api = Main.createAPI(config);
            check(api.server().settings().maxPlayers() == 3);
            check(api.server().occupiedSlots() == 0);
            check(api.world().seed() == 987);
            check(api.world().spawn().equals(new SpawnPoint(0.5, api.world().heightAt(0, 0) + 1, 0.5)));
            ResourcePack pack = api.resourcePack().file("catr", "message.txt", asset).build();
            pack.save(zip);
            check(pack.size() == Files.size(zip));
            try (ZipFile archive = new ZipFile(zip.toFile())) {
                var meta = archive.getEntry("pack.mcmeta");
                String json = new String(archive.getInputStream(meta).readAllBytes(), StandardCharsets.UTF_8);
                check(json.contains("\"description\":\"Мир \\\"Catr\\\" \\\\ 100%\""));
                check(archive.getEntry("assets/catr/message.txt") != null);
            }
            try (ResourcePack.Host host = pack.serveLocal()) {
                var offer = host.offer();
                check(offer.id().equals(pack.id()) && offer.sha1().equals(pack.sha1()));
                URI uri = URI.create(offer.url());
                check(uri.getHost().equals("127.0.0.1"));
                try (var input = uri.toURL().openStream()) {
                    check(Arrays.equals(input.readAllBytes(), Files.readAllBytes(zip)));
                }
            }
            var same = api.resourcePack().text("catr", "message.txt", "Привет").build();
            check(same.id().equals(pack.id()));
            var other = api.resourcePack().description("Другой").text("catr", "message.txt", "Привет").build();
            check(!other.id().equals(pack.id()));
            System.out.println("Catr API OK");
        } finally {
            Files.deleteIfExists(zip);
            Files.deleteIfExists(asset);
            Files.deleteIfExists(properties);
            Files.deleteIfExists(folder);
        }
    }
}
