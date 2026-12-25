package org.core.world;

import org.core.api.world.SpawnPoint;
import org.core.api.world.WorldView;

final class Terrain implements WorldView {
    static final int MIN_Y = -64, SEA = 63;
    static final int AIR = 0, STONE = 1, GRASS = 9, DIRT = 10, BEDROCK = 85,
            WATER = 86, SAND = 118, COAL = 133, LOG = 137, LEAVES = 279,
            PLANT = 2048, FLOWER = 2121;
    private final long seed;

    Terrain(long seed) {
        this.seed = seed;
    }

    private long hash(int x, int z, long salt) {
        long n = seed + x * 0x9e3779b97f4a7c15L + z * 0xc2b2ae3d27d4eb4fL + salt;
        n = (n ^ (n >>> 30)) * 0xbf58476d1ce4e5b9L;
        n = (n ^ (n >>> 27)) * 0x94d049bb133111ebL;
        return n ^ (n >>> 31);
    }

    private double sample(int x, int z, int scale) {
        return (hash(x, z, scale) >>> 11) * 0x1.0p-52 - 1;
    }

    private static double fade(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private double noise(int x, int z, int scale) {
        int i = Math.floorDiv(x, scale), j = Math.floorDiv(z, scale);
        double u = fade((x - i * scale) / (double) scale);
        double v = fade((z - j * scale) / (double) scale);
        return mix(mix(sample(i, j, scale), sample(i + 1, j, scale), u),
                mix(sample(i, j + 1, scale), sample(i + 1, j + 1, scale), u), v);
    }

    @Override
    public long seed() {
        return seed;
    }

    @Override
    public SpawnPoint spawn() {
        return new SpawnPoint(0.5, heightAt(0, 0) + 1, 0.5);
    }

    @Override
    public int heightAt(int x, int z) {
        double land = 67 + 17 * noise(x, z, 91) + 9 * noise(x, z, 35)
                + 3 * noise(x, z, 13) + noise(x, z, 6);
        double distance = Math.hypot(x, z);
        return (int) Math.round(mix(70, land, fade(Math.clamp((distance - 5) / 38, 0, 1))));
    }

    private boolean forest(int x, int z) {
        return noise(x, z, 57) > 0.05;
    }

    int biome(int x, int z) {
        int h = heightAt(x, z);
        if (h < SEA) return 35;
        if (h <= SEA + 1) return 3;
        return forest(x, z) ? 21 : 40;
    }

    int[][] generate(int cx, int cz) {
        int[][] sections = new int[24][];
        for (int i = 0; i < 11; i++) sections[i] = new int[4096];
        int ox = cx * 16, oz = cz * 16;
        for (int col = 0; col < 256; col++) {
            int x = ox + (col & 15), z = oz + (col >> 4);
            int h = heightAt(x, z);
            boolean beach = h <= SEA + 1;
            long r = hash(x, z, 107);
            for (int y = MIN_Y; y <= Math.max(h, SEA); y++) {
                int block;
                if (y == MIN_Y) block = BEDROCK;
                else if (y > h) block = WATER;
                else if (y < h - 3) block = (hash(x, z, 200 + y) & 127) == 0 ? COAL : STONE;
                else block = beach ? SAND : y == h ? GRASS : DIRT;
                set(sections, col, y, block);
            }
            if (!beach && (r & 7) == 0 && Math.max(Math.abs(x), Math.abs(z)) > 3) {
                set(sections, col, h + 1, (r & 56) == 0 ? FLOWER : PLANT);
            }
        }
        for (int x = ox - 2; x <= ox + 17; x++) {
            for (int z = oz - 2; z <= oz + 17; z++) {
                long r = hash(x, z, 109);
                if ((r & 63) != 0 || (Math.abs(x) <= 6 && Math.abs(z) <= 6)) continue;
                if (!forest(x, z) && (r & 448) != 0) continue;
                int base = heightAt(x, z);
                if (base <= SEA + 1) continue;
                int top = base + 4 + (int) ((r >>> 10) & 1);
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        int lx = x + dx - ox, lz = z + dz - oz;
                        if (lx < 0 || lx > 15 || lz < 0 || lz > 15) continue;
                        int col = lx + lz * 16;
                        if (dx == 0 && dz == 0) {
                            for (int y = base + 1; y <= top; y++) set(sections, col, y, LOG);
                        }
                        for (int y = top - 2; y <= top + 1; y++) {
                            int radius = y < top ? 2 : 1;
                            if (dx * dx + dz * dz > radius * radius + (y == top + 1 ? 0 : 1)) continue;
                            int old = get(sections, col, y);
                            if (old == AIR || old == PLANT || old == FLOWER) set(sections, col, y, LEAVES);
                        }
                    }
                }
            }
        }
        return sections;
    }

    static int get(int[][] sections, int col, int y) {
        int[] blocks = sections[(y - MIN_Y) >> 4];
        return blocks == null ? AIR : blocks[((y & 15) << 8) | col];
    }

    private static void set(int[][] sections, int col, int y, int block) {
        sections[(y - MIN_Y) >> 4][((y & 15) << 8) | col] = block;
    }
}
