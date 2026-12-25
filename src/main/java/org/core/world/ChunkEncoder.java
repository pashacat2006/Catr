package org.core.world;

import org.core.network.PacketIO;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.core.world.Terrain.*;

final class ChunkEncoder {
    private static final byte[] FULL_SKY = new byte[2048];
    static {
        Arrays.fill(FULL_SKY, (byte) 255);
    }

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream(65536);
    private final DataOutputStream out = new DataOutputStream(bytes);
    private final int[] indices = new int[FLOWER + 1];

    byte[] encode(Terrain terrain, int cx, int cz) throws IOException {
        int[][] blocks = terrain.generate(cx, cz);
        int[] surface = new int[256], motion = new int[256];
        byte[][] sky = new byte[26][];
        for (int i = 1; i <= 11; i++) sky[i] = new byte[2048];
        Arrays.fill(sky, 12, 26, FULL_SKY);
        for (int col = 0; col < 256; col++) {
            int light = 15;
            for (int y = MIN_Y + 11 * 16 - 1; y >= MIN_Y; y--) {
                int block = get(blocks, col, y);
                if (block != AIR && surface[col] == 0) surface[col] = y + 1 - MIN_Y;
                if (block != AIR && block != PLANT && block != FLOWER) {
                    if (motion[col] == 0) motion[col] = y + 1 - MIN_Y;
                    if (block != WATER && block != LEAVES) break;
                    if (--light == 0) break;
                }
                int index = ((y & 15) << 8) | col;
                sky[1 + ((y - MIN_Y) >> 4)][index >> 1] |= (byte) (light << ((index & 1) * 4));
            }
        }
        v(2);
        heightmap(1, surface);
        heightmap(4, motion);
        ByteArrayOutputStream sectionBytes = new ByteArrayOutputStream();
        DataOutputStream data = new DataOutputStream(sectionBytes);
        int[] biomes = new int[64];
        for (int i = 0; i < 16; i++) {
            int id = terrain.biome(cx * 16 + 4 * (i & 3) + 2, cz * 16 + 4 * (i >> 2) + 2);
            for (int j = i; j < 64; j += 16) biomes[j] = id;
        }
        for (int[] section : blocks) {
            if (section == null) {
                data.writeInt(0);
            } else {
                int count = 0;
                for (int id : section) if (id != AIR) count++;
                data.writeShort(count);
                palette(data, section, 4);
            }
            palette(data, biomes, 1);
        }
        v(sectionBytes.size());
        sectionBytes.writeTo(out);
        v(0);
        long all = (1L << 26) - 1, mask = 0;
        for (int i = 1; i < 26; i++) {
            if (sky[i] == FULL_SKY || !Arrays.equals(sky[i], EMPTY)) mask |= 1L << i;
        }
        v(1);
        out.writeLong(mask);
        v(0);
        v(1);
        out.writeLong(all ^ mask);
        v(1);
        out.writeLong(all);
        v(Long.bitCount(mask));
        for (int i = 1; i < 26; i++) {
            if ((mask & (1L << i)) == 0) continue;
            v(2048);
            out.write(sky[i]);
        }
        v(0);
        return bytes.toByteArray();
    }

    private static final byte[] EMPTY = new byte[2048];

    private void v(int n) throws IOException {
        PacketIO.writeVarInt(out, n);
    }

    private void heightmap(int type, int[] values) throws IOException {
        v(type);
        v(37);
        pack(out, values, 9, null);
    }

    private void palette(DataOutputStream data, int[] values, int minBits) throws IOException {
        int[] ids = new int[16];
        int size = 0;
        for (int id : values) {
            if (indices[id] == 0) {
                ids[size++] = id;
                indices[id] = size;
            }
        }
        int bits = size == 1 ? 0 : Math.max(minBits, 32 - Integer.numberOfLeadingZeros(size - 1));
        data.writeByte(bits);
        if (bits > 0) PacketIO.writeVarInt(data, size);
        for (int i = 0; i < size; i++) PacketIO.writeVarInt(data, ids[i]);
        if (bits > 0) pack(data, values, bits, indices);
        for (int i = 0; i < size; i++) indices[ids[i]] = 0;
    }

    private static void pack(DataOutputStream data, int[] values, int bits, int[] indices) throws IOException {
        int perLong = 64 / bits;
        for (int i = 0; i < values.length; i += perLong) {
            long word = 0;
            for (int j = 0; j < perLong && i + j < values.length; j++) {
                int id = values[i + j];
                word |= (long) (indices == null ? id : indices[id] - 1) << (bits * j);
            }
            data.writeLong(word);
        }
    }
}
