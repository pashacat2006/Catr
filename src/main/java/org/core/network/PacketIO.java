package org.core.network;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class PacketIO {
    public static byte[] readPacket(InputStream input, int maxLength) throws IOException {
        int length = 0;
        int multiplier = 1;

        for (int i = 0; i < 3; i++) {
            int value = input.read();
            if (value == -1) {
                return new byte[0];
            }

            length += (value % 128) * multiplier;
            if (value < 128) {
                if (length == 0 || length > maxLength) {
                    throw new IOException("Invalid packet length");
                }

                byte[] packet = input.readNBytes(length);
                if (packet.length != length) {
                    return new byte[0];
                }
                return packet;
            }
            multiplier *= 128;
        }

        throw new IOException("Invalid packet length");
    }

    public static void writeVarInt(OutputStream output, int value) throws IOException {
        while (value >= 128) {
            output.write(value % 128 + 128);
            value /= 128;
        }
        output.write(value);
    }

    public static void writePacket(OutputStream output, ByteArrayOutputStream body) throws IOException {
        writeVarInt(output, body.size());
        body.writeTo(output);
        output.flush();
    }
}
